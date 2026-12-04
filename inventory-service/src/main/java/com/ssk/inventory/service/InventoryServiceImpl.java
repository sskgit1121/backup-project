package com.ssk.inventory.service;

import com.ssk.context.TenantContext;
import com.ssk.exception.BadRequestException;
import com.ssk.exception.ConflictException;
import com.ssk.exception.NotFoundException;
import com.ssk.inventory.dto.InventoryRequest;
import com.ssk.inventory.dto.InventoryResponse;
import com.ssk.inventory.dto.StockHoldResponse;
import com.ssk.inventory.model.Inventory;
import com.ssk.inventory.model.StockHold;
import com.ssk.inventory.repository.InventoryRepository;
import com.ssk.inventory.repository.StockHoldRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockHoldRepository stockHoldRepository;

    public InventoryServiceImpl(InventoryRepository inventoryRepository,
                                StockHoldRepository stockHoldRepository) {
        this.inventoryRepository = inventoryRepository;
        this.stockHoldRepository = stockHoldRepository;
    }

    @Override
    @Transactional
    public InventoryResponse createInventory(InventoryRequest request) {
        String tenantId = TenantContext.requireTenantId();
        if (inventoryRepository.existsBySkuCodeAndTenantId(request.skuCode(), tenantId)) {
            throw new ConflictException("Inventory SKU already exists for this tenant");
        }

        Inventory inventory = new Inventory();
        inventory.setSkuCode(request.skuCode());
        inventory.setQuantity(request.quantity());
        return InventoryResponse.from(inventoryRepository.save(inventory));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isInStock(String skuCode, int quantity) {
        if (quantity < 0) {
            throw new BadRequestException("Quantity cannot be negative");
        }
        String tenantId = TenantContext.requireTenantId();
        return inventoryRepository.findBySkuCodeAndTenantId(skuCode, tenantId)
                .map(item -> item.getQuantity() - item.getHeldQuantity() >= quantity)
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(InventoryResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public InventoryResponse deductStock(String skuCode, Integer quantity) {
        return updateStockDelta(skuCode, -requirePositive(quantity));
    }

    @Override
    @Transactional
    public InventoryResponse restoreStock(String skuCode, Integer quantity) {
        return updateStockDelta(skuCode, requirePositive(quantity));
    }

    @Override
    @Transactional
    public InventoryResponse adjustStock(InventoryRequest request) {
        Inventory existing = findTenantInventory(request.skuCode());
        existing.setQuantity(request.quantity());
        return InventoryResponse.from(inventoryRepository.save(existing));
    }

    private InventoryResponse updateStockDelta(String skuCode, int delta) {
        Inventory inventory = findTenantInventory(skuCode);
        int updatedQty = inventory.getQuantity() + delta;
        if (updatedQty < 0) {
            throw new ConflictException("Insufficient stock level for SKU: " + skuCode);
        }
        inventory.setQuantity(updatedQty);
        return InventoryResponse.from(inventoryRepository.save(inventory));
    }

    @Override
    @Transactional
    public StockHoldResponse createHold(String skuCode, int quantity, long ttlSeconds) {
        int qty = requirePositive(quantity);
        long ttl = ttlSeconds > 0 ? ttlSeconds : 300;
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                Inventory inventory = findTenantInventory(skuCode);
                int available = inventory.getQuantity() - inventory.getHeldQuantity();
                if (available < qty) {
                    throw new ConflictException("Insufficient available stock for SKU: " + skuCode
                            + " (available=" + available + ", requested=" + qty + ")");
                }
                inventory.setHeldQuantity(inventory.getHeldQuantity() + qty);
                inventoryRepository.save(inventory);

                StockHold hold = new StockHold();
                hold.setSkuCode(skuCode);
                hold.setQuantity(qty);
                hold.setExpiresAt(Instant.now().plusSeconds(ttl));
                return StockHoldResponse.from(stockHoldRepository.save(hold));
            } catch (ObjectOptimisticLockingFailureException ex) {
                if (attempt == 2) {
                    throw new ConflictException("Concurrent stock update — please retry");
                }
            }
        }
        throw new ConflictException("Concurrent stock update — please retry");
    }

    @Override
    @Transactional
    public StockHoldResponse confirmHold(Long holdId) {
        StockHold hold = requireActiveHold(holdId);
        adjustHeldAndStock(hold, -hold.getQuantity(), -hold.getQuantity());
        hold.setStatus(StockHold.Status.CONFIRMED);
        return StockHoldResponse.from(stockHoldRepository.save(hold));
    }

    @Override
    @Transactional
    public StockHoldResponse releaseHold(Long holdId) {
        StockHold hold = requireActiveHold(holdId);
        adjustHeldAndStock(hold, -hold.getQuantity(), 0);
        hold.setStatus(StockHold.Status.RELEASED);
        return StockHoldResponse.from(stockHoldRepository.save(hold));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockHoldResponse> getAllHolds() {
        return stockHoldRepository.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(StockHoldResponse::from)
                .toList();
    }

    private StockHold requireActiveHold(Long holdId) {
        StockHold hold = stockHoldRepository
                .findByIdAndTenantId(holdId, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Stock hold not found with id: " + holdId));
        if (hold.getStatus() != StockHold.Status.HELD) {
            throw new ConflictException("Stock hold " + holdId + " is already " + hold.getStatus());
        }
        if (hold.getExpiresAt().isBefore(Instant.now())) {
            throw new ConflictException("Stock hold " + holdId + " has expired");
        }
        return hold;
    }

    /** heldDelta applies to heldQuantity; stockDelta applies to sellable quantity. */
    private void adjustHeldAndStock(StockHold hold, int heldDelta, int stockDelta) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                Inventory inventory = findTenantInventory(hold.getSkuCode());
                inventory.setHeldQuantity(inventory.getHeldQuantity() + heldDelta);
                int newQty = inventory.getQuantity() + stockDelta;
                if (newQty < 0) {
                    throw new ConflictException("Insufficient stock to confirm hold for SKU: " + hold.getSkuCode());
                }
                inventory.setQuantity(newQty);
                inventoryRepository.save(inventory);
                return;
            } catch (ObjectOptimisticLockingFailureException ex) {
                if (attempt == 2) {
                    throw new ConflictException("Concurrent stock update — please retry");
                }
            }
        }
        throw new ConflictException("Concurrent stock update — please retry");
    }

    private Inventory findTenantInventory(String skuCode) {
        String tenantId = TenantContext.requireTenantId();
        return inventoryRepository.findBySkuCodeAndTenantId(skuCode, tenantId)
                .orElseThrow(() -> new NotFoundException("SKU not found or access denied"));
    }

    private int requirePositive(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }
        return quantity;
    }
}

package com.ssk.inventory.service;

import com.ssk.context.TenantContext;
import com.ssk.exception.BadRequestException;
import com.ssk.exception.ConflictException;
import com.ssk.exception.NotFoundException;
import com.ssk.inventory.dto.InventoryRequest;
import com.ssk.inventory.dto.InventoryResponse;
import com.ssk.inventory.model.Inventory;
import com.ssk.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryServiceImpl(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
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
                .map(item -> item.getQuantity() >= quantity)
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

package com.ssk.inventory.service;

import com.ssk.context.TenantContext;
import com.ssk.inventory.dto.InventoryRequest;
import com.ssk.inventory.dto.InventoryResponse;
import com.ssk.inventory.model.Inventory;
import com.ssk.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public InventoryResponse createInventory(InventoryRequest request) {
        String tenantId = TenantContext.requireTenantId();

        if (request == null || request.skuCode() == null || request.skuCode().isBlank()) {
            throw new IllegalArgumentException("SKU code is required");
        }
        if (inventoryRepository.existsBySkuCodeAndTenantId(request.skuCode(), tenantId)) {
            throw new IllegalArgumentException("Inventory SKU already exists for this tenant");
        }

        Inventory inventory = new Inventory();
        inventory.setSkuCode(request.skuCode());
        inventory.setQuantity(request.quantity());
        return InventoryResponse.from(inventoryRepository.save(inventory));
    }

    @Transactional(readOnly = true)
    public boolean isInStock(String skuCode, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        String tenantId = TenantContext.requireTenantId();
        return inventoryRepository.findBySkuCodeAndTenantId(skuCode, tenantId)
                .map(item -> item.getQuantity() >= quantity)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        String tenantId = TenantContext.requireTenantId();
        return inventoryRepository.findAllByTenantId(tenantId).stream()
                .map(InventoryResponse::from)
                .toList();
    }

    @Transactional
    public InventoryResponse deductStock(String sku, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Deduction quantity must be greater than zero");
        }
        String tenantId = TenantContext.requireTenantId();

        Inventory inventory = inventoryRepository.findBySkuCodeAndTenantId(sku, tenantId)
                .orElseThrow(() -> new NoSuchElementException("SKU not found or access denied"));

        if (inventory.getQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock level for SKU: " + sku);
        }

        inventory.setQuantity(inventory.getQuantity() - quantity);
        return InventoryResponse.from(inventoryRepository.save(inventory));
    }

    @Transactional
    public InventoryResponse adjustStock(InventoryRequest request) {
        if (request == null || request.skuCode() == null || request.skuCode().isBlank()) {
            throw new IllegalArgumentException("SKU code is required");
        }
        String tenantId = TenantContext.requireTenantId();

        Inventory existing = inventoryRepository.findBySkuCodeAndTenantId(request.skuCode(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("SKU not found or access denied"));

        existing.setQuantity(request.quantity());
        return InventoryResponse.from(inventoryRepository.save(existing));
    }
}

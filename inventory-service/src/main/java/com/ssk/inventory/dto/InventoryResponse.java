package com.ssk.inventory.dto;

import com.ssk.inventory.model.Inventory;

import java.time.LocalDateTime;

/**
 * Response DTO decoupling API responses from JPA persistence entities.
 */
public record InventoryResponse(
        Long id,
        String tenantId,
        String skuCode,
        Integer quantity,
        String createdBy,
        LocalDateTime createdOn,
        String updatedBy,
        LocalDateTime updatedOn
) {
    public static InventoryResponse from(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getTenantId(),
                inventory.getSkuCode(),
                inventory.getQuantity(),
                inventory.getCreatedBy(),
                inventory.getCreatedOn(),
                inventory.getUpdatedBy(),
                inventory.getUpdatedOn()
        );
    }
}

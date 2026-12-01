package com.ssk.inventory.dto;

/**
 * Request payload for creating or adjusting inventory records.
 */
public record InventoryRequest(
        String skuCode,
        Integer quantity
) {
}

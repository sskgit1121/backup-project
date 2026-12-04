package com.ssk.inventory.dto;

import com.ssk.inventory.model.StockHold;

import java.time.Instant;

public record StockHoldResponse(
        Long id,
        String tenantId,
        String skuCode,
        Integer quantity,
        StockHold.Status status,
        Instant expiresAt,
        Instant createdAt
) {
    public static StockHoldResponse from(StockHold hold) {
        return new StockHoldResponse(
                hold.getId(),
                hold.getTenantId(),
                hold.getSkuCode(),
                hold.getQuantity(),
                hold.getStatus(),
                hold.getExpiresAt(),
                hold.getCreatedAt()
        );
    }
}

package com.ssk.order.dto;

import com.ssk.order.model.DiscountRule;

import java.math.BigDecimal;
import java.time.Instant;

public record DiscountRuleResponse(
        Long id,
        String tenantId,
        String name,
        String skuCode,
        Integer minQuantity,
        BigDecimal discountPercent,
        boolean active,
        Instant createdAt
) {
    public static DiscountRuleResponse from(DiscountRule rule) {
        return new DiscountRuleResponse(
                rule.getId(),
                rule.getTenantId(),
                rule.getName(),
                rule.getSkuCode(),
                rule.getMinQuantity(),
                rule.getDiscountPercent(),
                rule.isActive(),
                rule.getCreatedAt()
        );
    }
}

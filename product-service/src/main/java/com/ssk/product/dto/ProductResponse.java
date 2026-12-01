package com.ssk.product.dto;

import com.ssk.product.model.Product;

public record ProductResponse(
        String id,
        String tenantId,
        String skuCode,
        String name,
        Long price,
        String description
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getTenantId(),
                product.getSkuCode(),
                product.getName(),
                product.getPrice(),
                product.getName()
        );
    }
}

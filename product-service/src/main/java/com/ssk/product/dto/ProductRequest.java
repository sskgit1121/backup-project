package com.ssk.product.dto;

public record ProductRequest(
        String skuCode,
        String name,
        Long price
) {
}

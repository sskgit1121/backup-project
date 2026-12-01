package com.ssk.order.dto;

public record OrderRequest(
        String productId,
        String skuCode,
        int quantity
) {
}

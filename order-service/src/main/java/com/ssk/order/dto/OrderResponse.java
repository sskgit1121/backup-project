package com.ssk.order.dto;

import com.ssk.order.model.Order;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        String tenantId,
        String orderNumber,
        String skuCode,
        Integer quantity,
        BigDecimal totalPrice,
        BigDecimal discountPercent,
        String status,
        String message
) {
    public static OrderResponse from(Order order, String status, String message) {
        return new OrderResponse(
                order.getId(),
                order.getTenantId(),
                order.getOrderNumber(),
                order.getSkuCode(),
                order.getQuantity(),
                order.getPrice(),
                order.getDiscountPercent(),
                status,
                message
        );
    }
}

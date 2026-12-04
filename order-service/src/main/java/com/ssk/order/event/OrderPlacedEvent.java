package com.ssk.order.event;

import java.math.BigDecimal;

public record OrderPlacedEvent(
        String orderNumber,
        String skuCode,
        Integer quantity,
        BigDecimal totalPrice,
        String customerEmail,
        String tenantId
) {
}

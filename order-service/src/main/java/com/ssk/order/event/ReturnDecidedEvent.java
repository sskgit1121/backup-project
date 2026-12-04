package com.ssk.order.event;

public record ReturnDecidedEvent(
        String orderNumber,
        String status,
        String decidedBy,
        String tenantId
) {
}

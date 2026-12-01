package com.ssk.payment.dto;

import com.ssk.payment.model.Payment;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        String id,
        String tenantId,
        String orderNumber,
        BigDecimal amount,
        String method,
        Payment.Status status,
        Instant processedAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getTenantId(),
                payment.getOrderNumber(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getProcessedAt()
        );
    }
}

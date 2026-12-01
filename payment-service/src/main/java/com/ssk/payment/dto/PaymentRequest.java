package com.ssk.payment.dto;

import java.math.BigDecimal;

public record PaymentRequest(
        String orderNumber,
        BigDecimal amount,
        String method
) {
}

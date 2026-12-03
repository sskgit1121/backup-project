package com.ssk.order.dto;

import jakarta.validation.constraints.NotBlank;

public record ReturnRequest(
        @NotBlank(message = "Order number is required") String orderNumber,
        String reason
) {
}

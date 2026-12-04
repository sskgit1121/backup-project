package com.ssk.order.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderRequest(
        @NotBlank(message = "Product ID is required") String productId,
        @NotBlank(message = "SKU code is required") String skuCode,
        @Positive(message = "Quantity must be greater than zero") int quantity,
        String paymentMethod,
        String destinationAddress,
        @Email(message = "Customer email must be valid") String customerEmail,
        String idempotencyKey
) {
}

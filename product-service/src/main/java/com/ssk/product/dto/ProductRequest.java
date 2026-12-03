package com.ssk.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductRequest(
        @NotBlank(message = "SKU code is required") String skuCode,
        @NotBlank(message = "Product name is required") String name,
        @NotNull(message = "Price is required") @PositiveOrZero(message = "Price must be zero or positive") Long price
) {
}

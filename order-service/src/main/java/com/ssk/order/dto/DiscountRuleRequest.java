package com.ssk.order.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DiscountRuleRequest(
        @NotBlank(message = "Rule name is required") String name,
        String skuCode,
        @NotNull(message = "Minimum quantity is required") @Min(value = 1, message = "Minimum quantity must be at least 1") Integer minQuantity,
        @NotNull(message = "Discount percent is required")
        @DecimalMin(value = "0.01", message = "Discount must be greater than 0")
        @DecimalMax(value = "100.00", message = "Discount cannot exceed 100%")
        BigDecimal discountPercent,
        Boolean active
) {
}

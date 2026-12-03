package com.ssk.shipping.dto;

import jakarta.validation.constraints.NotBlank;

public record ShipmentRequest(
        @NotBlank(message = "Order number is required") String orderNumber,
        @NotBlank(message = "Destination address is required") String destinationAddress
) {
}

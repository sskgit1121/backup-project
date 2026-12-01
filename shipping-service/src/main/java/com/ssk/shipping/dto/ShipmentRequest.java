package com.ssk.shipping.dto;

public record ShipmentRequest(
        String orderNumber,
        String destinationAddress
) {
}

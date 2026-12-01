package com.ssk.shipping.dto;

import com.ssk.shipping.model.Shipment;

import java.time.Instant;

public record ShipmentResponse(
        String id,
        String tenantId,
        String orderNumber,
        String destinationAddress,
        Shipment.Status status,
        Instant updatedAt
) {
    public static ShipmentResponse from(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getTenantId(),
                shipment.getOrderNumber(),
                shipment.getDestinationAddress(),
                shipment.getStatus(),
                shipment.getUpdatedAt()
        );
    }
}

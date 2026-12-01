package com.ssk.shipping.service;

import com.ssk.context.TenantContext;
import com.ssk.shipping.dto.ShipmentRequest;
import com.ssk.shipping.dto.ShipmentResponse;
import com.ssk.shipping.model.Shipment;
import com.ssk.shipping.repository.ShipmentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;

    public ShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public ShipmentResponse createShipment(ShipmentRequest request) {
        if (request == null || request.orderNumber() == null || request.orderNumber().isBlank()) {
            throw new IllegalArgumentException("Order number is required");
        }
        if (request.destinationAddress() == null || request.destinationAddress().isBlank()) {
            throw new IllegalArgumentException("Destination address is required");
        }

        String tenantId = TenantContext.requireTenantId();
        Shipment shipment = new Shipment(
                UUID.randomUUID().toString(),
                tenantId,
                request.orderNumber(),
                request.destinationAddress(),
                Shipment.Status.CREATED,
                Instant.now()
        );
        return ShipmentResponse.from(shipmentRepository.save(shipment));
    }

    public ShipmentResponse updateStatus(String id, Shipment.Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Shipment status is required");
        }
        String tenantId = TenantContext.requireTenantId();
        Shipment shipment = shipmentRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Shipment not found with id: " + id));
        shipment.setStatus(status);
        shipment.setUpdatedAt(Instant.now());
        return ShipmentResponse.from(shipmentRepository.save(shipment));
    }

    public ShipmentResponse getShipmentById(String id) {
        String tenantId = TenantContext.requireTenantId();
        Shipment shipment = shipmentRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Shipment not found with id: " + id));
        return ShipmentResponse.from(shipment);
    }

    public List<ShipmentResponse> getAllShipments() {
        String tenantId = TenantContext.requireTenantId();
        return shipmentRepository.findAllByTenantId(tenantId).stream()
                .map(ShipmentResponse::from)
                .toList();
    }
}

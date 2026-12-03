package com.ssk.shipping.service;

import com.ssk.context.TenantContext;
import com.ssk.exception.BadRequestException;
import com.ssk.exception.NotFoundException;
import com.ssk.shipping.dto.ShipmentRequest;
import com.ssk.shipping.dto.ShipmentResponse;
import com.ssk.shipping.model.Shipment;
import com.ssk.shipping.repository.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentRepository shipmentRepository;

    public ShipmentServiceImpl(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    @Override
    @Transactional
    public ShipmentResponse createShipment(ShipmentRequest request) {
        Shipment shipment = new Shipment(
                UUID.randomUUID().toString(),
                TenantContext.requireTenantId(),
                request.orderNumber(),
                request.destinationAddress(),
                Shipment.Status.CREATED,
                Instant.now()
        );
        return ShipmentResponse.from(shipmentRepository.save(shipment));
    }

    @Override
    @Transactional
    public ShipmentResponse updateStatus(String id, Shipment.Status status) {
        if (status == null) {
            throw new BadRequestException("Shipment status is required");
        }
        Shipment shipment = shipmentRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Shipment not found with id: " + id));
        shipment.setStatus(status);
        shipment.setUpdatedAt(Instant.now());
        return ShipmentResponse.from(shipmentRepository.save(shipment));
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentById(String id) {
        Shipment shipment = shipmentRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Shipment not found with id: " + id));
        return ShipmentResponse.from(shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getAllShipments() {
        return shipmentRepository.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(ShipmentResponse::from)
                .toList();
    }
}

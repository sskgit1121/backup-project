package com.ssk.shipping.service;

import com.ssk.shipping.dto.ShipmentRequest;
import com.ssk.shipping.dto.ShipmentResponse;
import com.ssk.shipping.model.Shipment;

import java.util.List;

public interface ShipmentService {

    ShipmentResponse createShipment(ShipmentRequest request);

    ShipmentResponse updateStatus(String id, Shipment.Status status);

    ShipmentResponse getShipmentById(String id);

    List<ShipmentResponse> getAllShipments();
}

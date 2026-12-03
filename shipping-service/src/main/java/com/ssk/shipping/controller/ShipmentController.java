package com.ssk.shipping.controller;

import com.ssk.dto.ApiResponse;
import com.ssk.shipping.dto.ShipmentRequest;
import com.ssk.shipping.dto.ShipmentResponse;
import com.ssk.shipping.model.Shipment;
import com.ssk.shipping.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shipping")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('shipment:write', 'internal:service')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> createShipment(@Valid @RequestBody ShipmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Shipment created", shipmentService.createShipment(request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('shipment:write', 'internal:service')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> updateStatus(
            @PathVariable("id") String id,
            @RequestParam("status") Shipment.Status status) {
        return ResponseEntity.ok(ApiResponse.ok("Shipment status updated", shipmentService.updateStatus(id, status)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('shipment:read', 'internal:service')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> getShipment(@PathVariable("id") String id) {
        return ResponseEntity.ok(ApiResponse.ok(shipmentService.getShipmentById(id)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('shipment:read', 'internal:service')")
    public ResponseEntity<ApiResponse<List<ShipmentResponse>>> getAllShipments() {
        return ResponseEntity.ok(ApiResponse.ok(shipmentService.getAllShipments()));
    }
}

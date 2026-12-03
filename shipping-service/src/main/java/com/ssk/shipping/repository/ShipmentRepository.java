package com.ssk.shipping.repository;

import com.ssk.shipping.model.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, String> {

    Optional<Shipment> findByIdAndTenantId(String id, String tenantId);

    List<Shipment> findAllByTenantId(String tenantId);
}

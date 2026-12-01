package com.ssk.shipping.repository;

import com.ssk.repository.InMemoryTenantRepository;
import com.ssk.shipping.model.Shipment;
import org.springframework.stereotype.Repository;

@Repository
public class ShipmentRepository extends InMemoryTenantRepository<Shipment> {

    public ShipmentRepository() {
        super(Shipment::getId, Shipment::getTenantId);
    }
}

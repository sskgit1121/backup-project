package com.ssk.shipping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.time.Instant;

@Entity
@Table(name = "t_shipments", indexes = {
        @Index(name = "idx_shipments_tenant", columnList = "tenant_id"),
        @Index(name = "idx_shipments_tenant_order", columnList = "tenant_id,order_number")
})
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = String.class))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class Shipment {

    public enum Status {
        CREATED, IN_TRANSIT, DELIVERED, CANCELLED
    }

    @Id
    @Column(name = "id", length = 64)
    private String id;

    @Column(name = "tenant_id", nullable = false, updatable = false, length = 100)
    private String tenantId;

    @Column(name = "order_number", nullable = false)
    private String orderNumber;

    @Column(name = "destination_address", nullable = false)
    private String destinationAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public Shipment() {
    }

    public Shipment(String id, String tenantId, String orderNumber,
                    String destinationAddress, Status status, Instant updatedAt) {
        this.id = id;
        this.tenantId = tenantId;
        this.orderNumber = orderNumber;
        this.destinationAddress = destinationAddress;
        this.status = status;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    public void autoAssignTenantContext() {
        String currentTenant = com.ssk.context.TenantContext.requireTenantId();
        if (this.tenantId != null && !this.tenantId.isBlank() && !this.tenantId.equals(currentTenant)) {
            throw new IllegalStateException("Cannot create shipment for another tenant");
        }
        this.tenantId = currentTenant;
    }

    @PreUpdate
    public void guardTenantUpdate() {
        String currentTenant = com.ssk.context.TenantContext.requireTenantId();
        if (this.tenantId != null && !this.tenantId.equals(currentTenant)) {
            throw new IllegalStateException("Cannot modify shipment for another tenant");
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getDestinationAddress() { return destinationAddress; }
    public void setDestinationAddress(String destinationAddress) { this.destinationAddress = destinationAddress; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}

package com.ssk.shipping.model;

import java.time.Instant;

public class Shipment {

    public enum Status {
        CREATED, IN_TRANSIT, DELIVERED, CANCELLED
    }

    private String id;
    private String tenantId;
    private String orderNumber;
    private String destinationAddress;
    private Status status;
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

package com.ssk.order.model;

import jakarta.persistence.*;

import java.time.Instant;

import org.hibernate.annotations.Filter;

@Entity
@Table(name = "t_return_cases", indexes = {
        @Index(name = "idx_return_cases_tenant", columnList = "tenant_id"),
        @Index(name = "idx_return_cases_tenant_order", columnList = "tenant_id,order_number")
})
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class ReturnCase {

    public enum Status {
        PENDING, APPROVED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;

    @Column(name = "order_number", nullable = false)
    private String orderNumber;

    @Column(name = "reason")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.PENDING;

    @Column(name = "requested_by")
    private String requestedBy;

    @Column(name = "decided_by")
    private String decidedBy;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    public void autoAssignTenantContext() {
        String currentTenant = com.ssk.context.TenantContext.requireTenantId();
        if (this.tenantId != null && !this.tenantId.isBlank() && !this.tenantId.equals(currentTenant)) {
            throw new IllegalStateException("Cannot create return case for another tenant");
        }
        this.tenantId = currentTenant;
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public String getDecidedBy() { return decidedBy; }
    public void setDecidedBy(String decidedBy) { this.decidedBy = decidedBy; }
    public Instant getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Instant decidedAt) { this.decidedAt = decidedAt; }
    public Instant getCreatedAt() { return createdAt; }
}

package com.ssk.payment.model;

import java.math.BigDecimal;
import java.time.Instant;

public class Payment {

    public enum Status {
        COMPLETED, FAILED, REFUNDED
    }

    private String id;
    private String tenantId;
    private String orderNumber;
    private BigDecimal amount;
    private String method;
    private Status status;
    private Instant processedAt;

    public Payment() {
    }

    public Payment(String id, String tenantId, String orderNumber, BigDecimal amount,
                   String method, Status status, Instant processedAt) {
        this.id = id;
        this.tenantId = tenantId;
        this.orderNumber = orderNumber;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.processedAt = processedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getProcessedAt() { return processedAt; }
    public void setProcessedAt(Instant processedAt) { this.processedAt = processedAt; }
}

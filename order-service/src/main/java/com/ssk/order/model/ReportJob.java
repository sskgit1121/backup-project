package com.ssk.order.model;

import jakarta.persistence.*;

import java.time.Instant;

import org.hibernate.annotations.Filter;

/**
 * Async report/download job — mirrors the "request → background build → poll
 * status → fetch artifact" pattern. The artifact (PDF bytes) is stored in the
 * same row so no external object store is required.
 */
@Entity
@Table(name = "t_report_jobs", indexes = {
        @Index(name = "idx_report_jobs_tenant", columnList = "tenant_id"),
        @Index(name = "idx_report_jobs_tenant_token", columnList = "tenant_id,job_token"),
        @Index(name = "idx_report_jobs_status", columnList = "status")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_report_jobs_tenant_token", columnNames = {"tenant_id", "job_token"})
})
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class ReportJob {

    public enum ReportType {
        SALES_PDF
    }

    public enum Status {
        SUBMITTED, PROCESSING, COMPLETED, FAILED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;

    @Column(name = "job_token", nullable = false)
    private String jobToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false)
    private ReportType reportType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.SUBMITTED;

    @Column(name = "file_name")
    private String fileName;

    @Lob
    @Column(name = "file_data")
    private byte[] fileData;

    @Column(name = "error_message", length = 2000)
    private String errorMessage;

    @Column(name = "download_count", nullable = false)
    private int downloadCount = 0;

    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @PrePersist
    public void autoAssignTenantContext() {
        String currentTenant = com.ssk.context.TenantContext.requireTenantId();
        if (this.tenantId != null && !this.tenantId.isBlank() && !this.tenantId.equals(currentTenant)) {
            throw new IllegalStateException("Cannot create report job for another tenant");
        }
        this.tenantId = currentTenant;
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getJobToken() { return jobToken; }
    public void setJobToken(String jobToken) { this.jobToken = jobToken; }
    public ReportType getReportType() { return reportType; }
    public void setReportType(ReportType reportType) { this.reportType = reportType; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public byte[] getFileData() { return fileData; }
    public void setFileData(byte[] fileData) { this.fileData = fileData; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public int getDownloadCount() { return downloadCount; }
    public void setDownloadCount(int downloadCount) { this.downloadCount = downloadCount; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getProcessedAt() { return processedAt; }
    public void setProcessedAt(Instant processedAt) { this.processedAt = processedAt; }
}

package com.ssk.order.service;

import com.ssk.order.model.ReportJob;
import com.ssk.order.repository.ReportJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.function.Supplier;

/**
 * Report-job processing split into separate proxied transactions so a failure
 * in one phase can't poison another (and so TenantContext — which entity
 * guards read during flush — stays bound until each commit, cleared via
 * {@code afterCompletion}). Orchestrated by {@link ReportJobServiceImpl}.
 */
@Service
public class ReportJobWorker {

    private final ReportJobRepository reportJobRepository;
    private final ReportService reportService;

    public ReportJobWorker(ReportJobRepository reportJobRepository,
                           ReportService reportService) {
        this.reportJobRepository = reportJobRepository;
        this.reportService = reportService;
    }

    /** Phase 1 — atomically claim a SUBMITTED job so sweeps can't double-process it. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean claim(Long jobId, String tenantId) {
        return withTenant(tenantId, () -> {
            ReportJob job = reportJobRepository.findById(jobId).orElse(null);
            if (job == null || job.getStatus() != ReportJob.Status.SUBMITTED) {
                return false;
            }
            job.setStatus(ReportJob.Status.PROCESSING);
            reportJobRepository.save(job);
            return true;
        });
    }

    /** Phase 2 — generate the artifact bytes with the tenant bound (read-only). */
    public byte[] generate(ReportJob.ReportType reportType, String tenantId) {
        com.ssk.context.TenantContext.setTenantId(tenantId);
        try {
            return switch (reportType) {
                case SALES_PDF -> reportService.generateSalesReportPdf();
            };
        } finally {
            com.ssk.context.TenantContext.clear();
        }
    }

    /** Phase 3 — store artifact + mark COMPLETED. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(Long jobId, String tenantId, byte[] fileData, String fileName) {
        withTenant(tenantId, () -> {
            reportJobRepository.findById(jobId).ifPresent(job -> {
                job.setFileData(fileData);
                job.setFileName(fileName);
                job.setStatus(ReportJob.Status.COMPLETED);
                job.setProcessedAt(Instant.now());
                reportJobRepository.save(job);
            });
            return null;
        });
    }

    /** Phase 4 — mark FAILED with a truncated error message. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(Long jobId, String tenantId, String message) {
        withTenant(tenantId, () -> {
            reportJobRepository.findById(jobId).ifPresent(job -> {
                job.setStatus(ReportJob.Status.FAILED);
                job.setErrorMessage(message != null && message.length() > 1900
                        ? message.substring(0, 1900) : message);
                job.setProcessedAt(Instant.now());
                reportJobRepository.save(job);
            });
            return null;
        });
    }

    /**
     * Runs {@code work} with the tenant bound. When a transaction is active the
     * context is cleared in {@code afterCompletion} — entity tenant guards read
     * TenantContext during flush, which happens after the method returns.
     */
    private <T> T withTenant(String tenantId, Supplier<T> work) {
        com.ssk.context.TenantContext.setTenantId(tenantId);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    com.ssk.context.TenantContext.clear();
                }
            });
        }
        try {
            return work.get();
        } catch (RuntimeException ex) {
            com.ssk.context.TenantContext.clear();
            throw ex;
        }
    }
}

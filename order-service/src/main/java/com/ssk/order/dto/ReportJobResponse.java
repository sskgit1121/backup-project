package com.ssk.order.dto;

import com.ssk.order.model.ReportJob;

import java.time.Instant;

public record ReportJobResponse(
        String jobToken,
        ReportJob.ReportType reportType,
        ReportJob.Status status,
        String fileName,
        String errorMessage,
        int downloadCount,
        String createdBy,
        Instant createdAt,
        Instant processedAt
) {
    public static ReportJobResponse from(ReportJob job) {
        return new ReportJobResponse(
                job.getJobToken(),
                job.getReportType(),
                job.getStatus(),
                job.getFileName(),
                job.getErrorMessage(),
                job.getDownloadCount(),
                job.getCreatedBy(),
                job.getCreatedAt(),
                job.getProcessedAt()
        );
    }
}

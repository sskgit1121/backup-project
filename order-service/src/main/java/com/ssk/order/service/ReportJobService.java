package com.ssk.order.service;

import com.ssk.order.dto.ReportJobResponse;
import com.ssk.order.model.ReportJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReportJobService {

    /** Submit an async report job. Returns 202-style response with jobToken. */
    ReportJobResponse requestReport(ReportJob.ReportType reportType);

    ReportJobResponse getStatus(String jobToken);

    Page<ReportJobResponse> getHistory(Pageable pageable);

    /** Returns PDF bytes for a COMPLETED job; increments downloadCount. */
    ReportJob download(String jobToken);

    /** Scheduler entry — processes all SUBMITTED jobs across tenants. */
    int processPendingJobs();
}

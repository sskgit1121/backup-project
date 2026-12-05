package com.ssk.order.repository;

import com.ssk.order.model.ReportJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReportJobRepository extends JpaRepository<ReportJob, Long> {

    Optional<ReportJob> findByJobTokenAndTenantId(String jobToken, String tenantId);

    Page<ReportJob> findAllByTenantIdOrderByCreatedAtDesc(String tenantId, Pageable pageable);

    /** Cross-tenant scan — only called with NO tenant context (scheduler). */
    List<ReportJob> findByStatus(ReportJob.Status status);
}

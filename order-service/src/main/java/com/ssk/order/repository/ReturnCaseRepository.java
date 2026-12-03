package com.ssk.order.repository;

import com.ssk.order.model.ReturnCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReturnCaseRepository extends JpaRepository<ReturnCase, Long> {

    List<ReturnCase> findAllByTenantId(String tenantId);

    Optional<ReturnCase> findByIdAndTenantId(Long id, String tenantId);

    boolean existsByOrderNumberAndTenantIdAndStatus(String orderNumber, String tenantId, ReturnCase.Status status);
}

package com.ssk.payment.repository;

import com.ssk.payment.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    Optional<Payment> findByIdAndTenantId(String id, String tenantId);

    Optional<Payment> findByOrderNumberAndTenantId(String orderNumber, String tenantId);

    boolean existsByOrderNumberAndTenantId(String orderNumber, String tenantId);

    List<Payment> findAllByTenantId(String tenantId);
}

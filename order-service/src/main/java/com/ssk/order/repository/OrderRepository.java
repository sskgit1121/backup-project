package com.ssk.order.repository;

import com.ssk.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdAndTenantId(Long id, String tenantId);

    List<Order> findAllByTenantId(String tenantId);

    Optional<Order> findByOrderNumberAndTenantId(String orderNumber, String tenantId);

    Optional<Order> findByIdempotencyKeyAndTenantId(String idempotencyKey, String tenantId);
}

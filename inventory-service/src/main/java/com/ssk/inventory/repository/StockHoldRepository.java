package com.ssk.inventory.repository;

import com.ssk.inventory.model.StockHold;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface StockHoldRepository extends JpaRepository<StockHold, Long> {

    List<StockHold> findAllByTenantId(String tenantId);

    Optional<StockHold> findByIdAndTenantId(Long id, String tenantId);

    List<StockHold> findByStatusAndExpiresAtBefore(StockHold.Status status, Instant before);
}

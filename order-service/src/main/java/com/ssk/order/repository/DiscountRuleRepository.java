package com.ssk.order.repository;

import com.ssk.order.model.DiscountRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiscountRuleRepository extends JpaRepository<DiscountRule, Long> {

    List<DiscountRule> findAllByTenantId(String tenantId);

    List<DiscountRule> findByTenantIdAndActiveTrue(String tenantId);

    java.util.Optional<DiscountRule> findByIdAndTenantId(Long id, String tenantId);
}

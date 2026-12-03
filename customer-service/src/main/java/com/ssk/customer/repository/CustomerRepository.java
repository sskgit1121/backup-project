package com.ssk.customer.repository;

import com.ssk.customer.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    Optional<Customer> findByIdAndTenantId(String id, String tenantId);

    List<Customer> findAllByTenantId(String tenantId);
}

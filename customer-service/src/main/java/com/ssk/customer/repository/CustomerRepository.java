package com.ssk.customer.repository;

import com.ssk.customer.model.Customer;
import com.ssk.repository.InMemoryTenantRepository;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepository extends InMemoryTenantRepository<Customer> {

    public CustomerRepository() {
        super(Customer::getId, Customer::getTenantId);
    }
}

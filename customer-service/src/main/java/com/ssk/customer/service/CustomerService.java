package com.ssk.customer.service;

import com.ssk.context.TenantContext;
import com.ssk.customer.dto.CustomerRequest;
import com.ssk.customer.dto.CustomerResponse;
import com.ssk.customer.model.Customer;
import com.ssk.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        validateRequest(request);
        String tenantId = TenantContext.requireTenantId();

        Customer customer = new Customer(
                UUID.randomUUID().toString(),
                tenantId,
                request.fullName(),
                request.email(),
                request.phone(),
                Instant.now()
        );
        return CustomerResponse.from(customerRepository.save(customer));
    }

    public CustomerResponse getCustomerById(String id) {
        String tenantId = TenantContext.requireTenantId();
        Customer customer = customerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Customer not found with id: " + id));
        return CustomerResponse.from(customer);
    }

    public List<CustomerResponse> getAllCustomers() {
        String tenantId = TenantContext.requireTenantId();
        return customerRepository.findAllByTenantId(tenantId).stream()
                .map(CustomerResponse::from)
                .toList();
    }

    public CustomerResponse updateCustomer(String id, CustomerRequest request) {
        validateRequest(request);
        String tenantId = TenantContext.requireTenantId();
        Customer existing = customerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Customer not found with id: " + id));

        existing.setFullName(request.fullName());
        existing.setEmail(request.email());
        existing.setPhone(request.phone());
        return CustomerResponse.from(customerRepository.save(existing));
    }

    private void validateRequest(CustomerRequest request) {
        if (request == null || request.fullName() == null || request.fullName().isBlank()) {
            throw new IllegalArgumentException("Customer full name is required");
        }
        if (request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("Customer email is required");
        }
    }
}

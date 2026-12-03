package com.ssk.customer.service;

import com.ssk.context.TenantContext;
import com.ssk.exception.NotFoundException;
import com.ssk.customer.dto.CustomerRequest;
import com.ssk.customer.dto.CustomerResponse;
import com.ssk.customer.model.Customer;
import com.ssk.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = new Customer(
                UUID.randomUUID().toString(),
                TenantContext.requireTenantId(),
                request.fullName(),
                request.email(),
                request.phone(),
                Instant.now()
        );
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(String id) {
        Customer customer = customerRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Customer not found with id: " + id));
        return CustomerResponse.from(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(CustomerResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public CustomerResponse updateCustomer(String id, CustomerRequest request) {
        Customer existing = customerRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Customer not found with id: " + id));
        existing.setFullName(request.fullName());
        existing.setEmail(request.email());
        existing.setPhone(request.phone());
        return CustomerResponse.from(customerRepository.save(existing));
    }
}

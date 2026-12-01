package com.ssk.customer.dto;

import com.ssk.customer.model.Customer;

import java.time.Instant;

public record CustomerResponse(
        String id,
        String tenantId,
        String fullName,
        String email,
        String phone,
        Instant createdAt
) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getTenantId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getCreatedAt()
        );
    }
}

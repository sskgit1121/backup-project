package com.ssk.customer.dto;

public record CustomerRequest(
        String fullName,
        String email,
        String phone
) {
}

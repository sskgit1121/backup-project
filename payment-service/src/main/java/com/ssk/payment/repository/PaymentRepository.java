package com.ssk.payment.repository;

import com.ssk.payment.model.Payment;
import com.ssk.repository.InMemoryTenantRepository;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentRepository extends InMemoryTenantRepository<Payment> {

    public PaymentRepository() {
        super(Payment::getId, Payment::getTenantId);
    }
}

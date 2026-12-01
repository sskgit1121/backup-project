package com.ssk.payment.service;

import com.ssk.context.TenantContext;
import com.ssk.payment.dto.PaymentRequest;
import com.ssk.payment.dto.PaymentResponse;
import com.ssk.payment.model.Payment;
import com.ssk.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public PaymentResponse processPayment(PaymentRequest request) {
        if (request == null || request.orderNumber() == null || request.orderNumber().isBlank()) {
            throw new IllegalArgumentException("Order number is required");
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }

        String tenantId = TenantContext.requireTenantId();
        String method = (request.method() == null || request.method().isBlank()) ? "CARD" : request.method();

        Payment payment = new Payment(
                UUID.randomUUID().toString(),
                tenantId,
                request.orderNumber(),
                request.amount(),
                method,
                Payment.Status.COMPLETED,
                Instant.now()
        );
        return PaymentResponse.from(paymentRepository.save(payment));
    }

    public PaymentResponse getPaymentById(String id) {
        String tenantId = TenantContext.requireTenantId();
        Payment payment = paymentRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Payment not found with id: " + id));
        return PaymentResponse.from(payment);
    }

    public List<PaymentResponse> getAllPayments() {
        String tenantId = TenantContext.requireTenantId();
        return paymentRepository.findAllByTenantId(tenantId).stream()
                .map(PaymentResponse::from)
                .toList();
    }
}

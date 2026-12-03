package com.ssk.payment.service;

import com.ssk.context.TenantContext;
import com.ssk.exception.ConflictException;
import com.ssk.exception.NotFoundException;
import com.ssk.payment.dto.PaymentRequest;
import com.ssk.payment.dto.PaymentResponse;
import com.ssk.payment.model.Payment;
import com.ssk.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        String tenantId = TenantContext.requireTenantId();
        if (paymentRepository.existsByOrderNumberAndTenantId(request.orderNumber(), tenantId)) {
            throw new ConflictException("Payment already exists for order: " + request.orderNumber());
        }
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

    @Override
    @Transactional
    public PaymentResponse refundPayment(String orderNumber) {
        Payment payment = paymentRepository
                .findByOrderNumberAndTenantId(orderNumber, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Payment not found for order: " + orderNumber));
        if (payment.getStatus() != Payment.Status.COMPLETED) {
            throw new ConflictException("Payment for order " + orderNumber + " is not in a refundable state");
        }
        payment.setStatus(Payment.Status.REFUNDED);
        return PaymentResponse.from(paymentRepository.save(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(String id) {
        Payment payment = paymentRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Payment not found with id: " + id));
        return PaymentResponse.from(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(PaymentResponse::from)
                .toList();
    }
}

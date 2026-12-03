package com.ssk.payment.service;

import com.ssk.payment.dto.PaymentRequest;
import com.ssk.payment.dto.PaymentResponse;

import java.util.List;

public interface PaymentService {

    PaymentResponse processPayment(PaymentRequest request);

    PaymentResponse refundPayment(String orderNumber);

    PaymentResponse getPaymentById(String id);

    List<PaymentResponse> getAllPayments();
}

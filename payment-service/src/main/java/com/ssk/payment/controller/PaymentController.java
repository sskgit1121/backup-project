package com.ssk.payment.controller;

import com.ssk.dto.ApiResponse;
import com.ssk.payment.dto.PaymentRequest;
import com.ssk.payment.dto.PaymentResponse;
import com.ssk.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/process")
    @PreAuthorize("hasAnyAuthority('payment:write', 'internal:service')")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Payment processed", paymentService.processPayment(request)));
    }

    @PostMapping("/{orderNumber}/refund")
    @PreAuthorize("hasAnyAuthority('payment:write', 'internal:service')")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(@PathVariable("orderNumber") String orderNumber) {
        return ResponseEntity.ok(ApiResponse.ok("Payment refunded", paymentService.refundPayment(orderNumber)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('payment:read', 'internal:service')")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(@PathVariable("id") String id) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.getPaymentById(id)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('payment:read', 'internal:service')")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.getAllPayments()));
    }
}

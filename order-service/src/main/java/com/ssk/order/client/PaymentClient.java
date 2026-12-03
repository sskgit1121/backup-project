package com.ssk.order.client;

import com.ssk.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/api/payments/process")
    ApiResponse<Object> processPayment(@RequestBody PaymentPayload request);

    @PostMapping("/api/payments/{orderNumber}/refund")
    ApiResponse<Object> refundPayment(@PathVariable("orderNumber") String orderNumber);

    record PaymentPayload(String orderNumber, BigDecimal amount, String method) {}
}

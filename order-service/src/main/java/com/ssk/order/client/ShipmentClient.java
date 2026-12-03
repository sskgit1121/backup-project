package com.ssk.order.client;

import com.ssk.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "shipping-service")
public interface ShipmentClient {

    @PostMapping("/api/shipping")
    ApiResponse<Object> createShipment(@RequestBody ShipmentPayload request);

    record ShipmentPayload(String orderNumber, String destinationAddress) {}
}

package com.ssk.order.client;

import com.ssk.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/api/notifications")
    ApiResponse<Object> sendNotification(@RequestBody NotificationPayload request);

    record NotificationPayload(String recipient, String message, String channel) {}
}

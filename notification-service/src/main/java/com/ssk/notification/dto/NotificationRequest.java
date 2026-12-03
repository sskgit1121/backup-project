package com.ssk.notification.dto;

import com.ssk.notification.model.Notification;
import jakarta.validation.constraints.NotBlank;

public record NotificationRequest(
        @NotBlank(message = "Recipient is required") String recipient,
        @NotBlank(message = "Message is required") String message,
        Notification.Channel channel
) {
}

package com.ssk.notification.dto;

import com.ssk.notification.model.Notification;

public record NotificationRequest(
        String recipient,
        String message,
        Notification.Channel channel
) {
}

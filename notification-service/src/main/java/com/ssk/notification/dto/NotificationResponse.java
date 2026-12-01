package com.ssk.notification.dto;

import com.ssk.notification.model.Notification;

import java.time.Instant;

public record NotificationResponse(
        String id,
        String tenantId,
        String recipient,
        String message,
        Notification.Channel channel,
        Instant sentAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTenantId(),
                notification.getRecipient(),
                notification.getMessage(),
                notification.getChannel(),
                notification.getSentAt()
        );
    }
}

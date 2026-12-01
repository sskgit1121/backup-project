package com.ssk.notification.service;

import com.ssk.context.TenantContext;
import com.ssk.notification.dto.NotificationRequest;
import com.ssk.notification.dto.NotificationResponse;
import com.ssk.notification.model.Notification;
import com.ssk.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public NotificationResponse sendNotification(NotificationRequest request) {
        if (request == null || request.recipient() == null || request.recipient().isBlank()) {
            throw new IllegalArgumentException("Notification recipient is required");
        }
        if (request.message() == null || request.message().isBlank()) {
            throw new IllegalArgumentException("Notification message is required");
        }

        String tenantId = TenantContext.requireTenantId();
        Notification.Channel channel = request.channel() != null ? request.channel() : Notification.Channel.EMAIL;

        Notification notification = new Notification(
                UUID.randomUUID().toString(),
                tenantId,
                request.recipient(),
                request.message(),
                channel,
                Instant.now()
        );
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    public List<NotificationResponse> getAllNotifications() {
        String tenantId = TenantContext.requireTenantId();
        return notificationRepository.findAllByTenantId(tenantId).stream()
                .map(NotificationResponse::from)
                .toList();
    }
}

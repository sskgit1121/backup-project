package com.ssk.notification.service;

import com.ssk.context.TenantContext;
import com.ssk.notification.dto.NotificationRequest;
import com.ssk.notification.dto.NotificationResponse;
import com.ssk.notification.model.Notification;
import com.ssk.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public NotificationResponse sendNotification(NotificationRequest request) {
        Notification.Channel channel = request.channel() != null ? request.channel() : Notification.Channel.EMAIL;
        Notification notification = new Notification(
                UUID.randomUUID().toString(),
                TenantContext.requireTenantId(),
                request.recipient(),
                request.message(),
                channel,
                Instant.now()
        );
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getAllNotifications() {
        return notificationRepository.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(NotificationResponse::from)
                .toList();
    }
}

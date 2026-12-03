package com.ssk.notification.service;

import com.ssk.notification.dto.NotificationRequest;
import com.ssk.notification.dto.NotificationResponse;

import java.util.List;

public interface NotificationService {

    NotificationResponse sendNotification(NotificationRequest request);

    List<NotificationResponse> getAllNotifications();
}

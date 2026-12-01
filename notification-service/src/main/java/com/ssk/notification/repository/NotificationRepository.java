package com.ssk.notification.repository;

import com.ssk.notification.model.Notification;
import com.ssk.repository.InMemoryTenantRepository;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository extends InMemoryTenantRepository<Notification> {

    public NotificationRepository() {
        super(Notification::getId, Notification::getTenantId);
    }
}

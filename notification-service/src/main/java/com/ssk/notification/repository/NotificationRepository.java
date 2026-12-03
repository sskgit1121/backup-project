package com.ssk.notification.repository;

import com.ssk.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, String> {

    Optional<Notification> findByIdAndTenantId(String id, String tenantId);

    List<Notification> findAllByTenantId(String tenantId);
}

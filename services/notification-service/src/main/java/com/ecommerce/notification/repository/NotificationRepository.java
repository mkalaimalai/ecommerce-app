package com.ecommerce.notification.repository;

import com.ecommerce.notification.domain.Notification;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.domain.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByUserId(UUID userId, Pageable pageable);

    List<Notification> findByStatus(NotificationStatus status);

    List<Notification> findByUserIdAndType(UUID userId, NotificationType type);
}

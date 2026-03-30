package com.ecommerce.notification.service;

import com.ecommerce.notification.domain.Notification;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.dto.NotificationResponse;
import com.ecommerce.notification.dto.SendNotificationRequest;
import com.ecommerce.notification.exception.NotificationNotFoundException;
import com.ecommerce.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationResponse sendNotification(SendNotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.userId());
        notification.setType(request.type());
        notification.setChannel(request.channel());
        notification.setRecipient(request.recipient());
        notification.setSubject(request.subject());
        notification.setMessage(request.message());
        notification.setStatus(NotificationStatus.PENDING);

        notification = notificationRepository.save(notification);

        // Simulate sending notification
        try {
            log.info("Sending {} notification to {} via {}", request.type(), request.recipient(), request.channel());
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(Instant.now());
            log.info("Notification sent successfully to {}", request.recipient());
        } catch (Exception e) {
            log.error("Failed to send notification to {}: {}", request.recipient(), e.getMessage());
            notification.setStatus(NotificationStatus.FAILED);
            notification.setFailureReason(e.getMessage());
        }

        notification = notificationRepository.save(notification);
        return toResponse(notification);
    }

    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));
        return toResponse(notification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotificationsByUser(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserId(userId, pageable)
                .map(this::toResponse);
    }

    public List<NotificationResponse> retryFailedNotifications() {
        List<Notification> failedNotifications = notificationRepository.findByStatus(NotificationStatus.FAILED);
        log.info("Retrying {} failed notifications", failedNotifications.size());

        return failedNotifications.stream()
                .map(notification -> {
                    try {
                        log.info("Retrying notification {} to {}", notification.getId(), notification.getRecipient());
                        notification.setStatus(NotificationStatus.SENT);
                        notification.setSentAt(Instant.now());
                        notification.setFailureReason(null);
                    } catch (Exception e) {
                        log.error("Retry failed for notification {}: {}", notification.getId(), e.getMessage());
                        notification.setFailureReason(e.getMessage());
                    }
                    return toResponse(notificationRepository.save(notification));
                })
                .toList();
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getUserId(),
                notification.getType(),
                notification.getChannel(),
                notification.getRecipient(),
                notification.getSubject(),
                notification.getMessage(),
                notification.getStatus(),
                notification.getSentAt(),
                notification.getFailureReason(),
                notification.getCreatedAt()
        );
    }
}

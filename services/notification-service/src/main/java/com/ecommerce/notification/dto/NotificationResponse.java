package com.ecommerce.notification.dto;

import com.ecommerce.notification.domain.NotificationChannel;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.domain.NotificationType;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        UUID userId,
        NotificationType type,
        NotificationChannel channel,
        String recipient,
        String subject,
        String message,
        NotificationStatus status,
        Instant sentAt,
        String failureReason,
        Instant createdAt
) {
}

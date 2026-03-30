package com.ecommerce.notification.dto;

import com.ecommerce.notification.domain.NotificationChannel;
import com.ecommerce.notification.domain.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SendNotificationRequest(
        @NotNull UUID userId,
        @NotNull NotificationType type,
        @NotNull NotificationChannel channel,
        @NotBlank String recipient,
        String subject,
        @NotBlank String message
) {
}

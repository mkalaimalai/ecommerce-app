package com.ecommerce.notification.service;

import com.ecommerce.notification.domain.Notification;
import com.ecommerce.notification.domain.NotificationChannel;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.domain.NotificationType;
import com.ecommerce.notification.dto.NotificationResponse;
import com.ecommerce.notification.dto.SendNotificationRequest;
import com.ecommerce.notification.exception.NotificationNotFoundException;
import com.ecommerce.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private UUID notificationId;
    private UUID userId;
    private Notification sampleNotification;

    @BeforeEach
    void setUp() {
        notificationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        sampleNotification = createSampleNotification();
    }

    @Nested
    @DisplayName("sendNotification")
    class SendNotification {
        @Test
        @DisplayName("should send notification and set status to SENT")
        void shouldSendNotification() {
            var request = new SendNotificationRequest(userId, NotificationType.ORDER_CONFIRMATION,
                    NotificationChannel.EMAIL, "user@example.com", "Order Confirmed", "Your order is confirmed");
            when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
                Notification n = inv.getArgument(0);
                n.setId(notificationId);
                n.setCreatedAt(Instant.now());
                return n;
            });

            NotificationResponse response = notificationService.sendNotification(request);

            assertThat(response.status()).isEqualTo(NotificationStatus.SENT);
            assertThat(response.recipient()).isEqualTo("user@example.com");
            verify(notificationRepository, times(2)).save(any(Notification.class));
        }
    }

    @Nested
    @DisplayName("getNotificationById")
    class GetNotificationById {
        @Test
        @DisplayName("should return notification when found")
        void shouldReturnNotification() {
            when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(sampleNotification));

            NotificationResponse response = notificationService.getNotificationById(notificationId);

            assertThat(response.id()).isEqualTo(notificationId);
        }

        @Test
        @DisplayName("should throw when not found")
        void shouldThrowWhenNotFound() {
            when(notificationRepository.findById(notificationId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> notificationService.getNotificationById(notificationId))
                    .isInstanceOf(NotificationNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("retryFailedNotifications")
    class RetryFailedNotifications {
        @Test
        @DisplayName("should retry failed notifications and set to SENT")
        void shouldRetryFailed() {
            Notification failed = createSampleNotification();
            failed.setStatus(NotificationStatus.FAILED);
            failed.setFailureReason("Connection timeout");
            when(notificationRepository.findByStatus(NotificationStatus.FAILED)).thenReturn(List.of(failed));
            when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            List<NotificationResponse> results = notificationService.retryFailedNotifications();

            assertThat(results).hasSize(1);
            assertThat(results.get(0).status()).isEqualTo(NotificationStatus.SENT);
        }
    }

    private Notification createSampleNotification() {
        Notification notification = new Notification();
        notification.setId(notificationId);
        notification.setUserId(userId);
        notification.setType(NotificationType.ORDER_CONFIRMATION);
        notification.setChannel(NotificationChannel.EMAIL);
        notification.setRecipient("user@example.com");
        notification.setSubject("Order Confirmed");
        notification.setMessage("Your order is confirmed");
        notification.setStatus(NotificationStatus.SENT);
        notification.setSentAt(Instant.now());
        notification.setCreatedAt(Instant.now());
        return notification;
    }
}

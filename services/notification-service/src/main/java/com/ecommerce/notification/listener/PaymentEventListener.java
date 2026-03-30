package com.ecommerce.notification.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.notification.domain.Notification;
import com.ecommerce.notification.domain.NotificationChannel;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.domain.NotificationType;
import com.ecommerce.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class PaymentEventListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventListener.class);
    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = "payment-events", groupId = "notification-service")
    @Transactional
    public void handlePaymentEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "PAYMENT_COMPLETED" -> createPaymentNotification(event, NotificationType.PAYMENT_RECEIVED,
                    "Payment Received", "Payment of $%s has been received for your order.");
            case "PAYMENT_FAILED" -> createPaymentNotification(event, NotificationType.PAYMENT_FAILED,
                    "Payment Failed", "Payment of $%s has failed. Please update your payment method.");
            default -> log.debug("Ignoring payment event type: {}", event.eventType());
        }
    }

    private void createPaymentNotification(IntegrationEvent event, NotificationType type, String subject, String messageTemplate) {
        String userId = (String) event.payloadAsMap().get("userId");
        String amount = (String) event.payloadAsMap().get("amount");
        log.info("Creating {} notification for user: {}", type, userId);

        Notification notification = new Notification();
        notification.setUserId(UUID.fromString(userId));
        notification.setType(type);
        notification.setChannel(NotificationChannel.EMAIL);
        notification.setStatus(NotificationStatus.SENT);
        notification.setRecipient(userId);
        notification.setSubject(subject);
        notification.setMessage(String.format(messageTemplate, amount));
        notification.setSentAt(Instant.now());
        notification.setCreatedAt(Instant.now());

        notificationRepository.save(notification);
    }
}

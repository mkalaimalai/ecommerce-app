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
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);
    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = "order-events", groupId = "notification-service")
    @Transactional
    public void handleOrderEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "ORDER_CREATED" -> createNotification(event, NotificationType.ORDER_CONFIRMATION,
                    "Order Confirmation", "Your order %s has been placed successfully.");
            case "ORDER_CANCELLED" -> createNotification(event, NotificationType.ORDER_CONFIRMATION,
                    "Order Cancelled", "Your order %s has been cancelled.");
            default -> log.debug("Ignoring order event type: {}", event.eventType());
        }
    }

    private void createNotification(IntegrationEvent event, NotificationType type, String subject, String messageTemplate) {
        String userId = (String) event.payloadAsMap().get("userId");
        String orderNumber = (String) event.payloadAsMap().get("orderNumber");
        log.info("Creating {} notification for user: {}", type, userId);

        Notification notification = new Notification();
        notification.setUserId(UUID.fromString(userId));
        notification.setType(type);
        notification.setChannel(NotificationChannel.EMAIL);
        notification.setStatus(NotificationStatus.SENT);
        notification.setRecipient(userId);
        notification.setSubject(subject);
        notification.setMessage(String.format(messageTemplate, orderNumber));
        notification.setSentAt(Instant.now());
        notification.setCreatedAt(Instant.now());

        notificationRepository.save(notification);
        log.info("Notification created for user: {}", userId);
    }
}

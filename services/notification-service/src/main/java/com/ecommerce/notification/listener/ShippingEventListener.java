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
public class ShippingEventListener {

    private static final Logger log = LoggerFactory.getLogger(ShippingEventListener.class);
    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = "shipping-events", groupId = "notification-service")
    @Transactional
    public void handleShippingEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "SHIPMENT_CREATED" -> {
                String trackingNumber = (String) event.payloadAsMap().get("trackingNumber");
                String orderId = (String) event.payloadAsMap().get("orderId");
                createShippingNotification(orderId, NotificationType.ORDER_SHIPPED,
                        "Order Shipped", "Your order has been shipped. Tracking number: " + trackingNumber);
            }
            case "SHIPMENT_DELIVERED" -> {
                String orderId = (String) event.payloadAsMap().get("orderId");
                createShippingNotification(orderId, NotificationType.ORDER_DELIVERED,
                        "Order Delivered", "Your order has been delivered.");
            }
            default -> log.debug("Ignoring shipping event type: {}", event.eventType());
        }
    }

    private void createShippingNotification(String orderId, NotificationType type, String subject, String message) {
        log.info("Creating {} notification for order: {}", type, orderId);

        Notification notification = new Notification();
        notification.setUserId(UUID.randomUUID());
        notification.setType(type);
        notification.setChannel(NotificationChannel.EMAIL);
        notification.setStatus(NotificationStatus.SENT);
        notification.setRecipient(orderId);
        notification.setSubject(subject);
        notification.setMessage(message);
        notification.setSentAt(Instant.now());
        notification.setCreatedAt(Instant.now());

        notificationRepository.save(notification);
    }
}

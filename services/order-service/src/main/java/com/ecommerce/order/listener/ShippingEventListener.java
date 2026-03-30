package com.ecommerce.order.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class ShippingEventListener {

    private static final Logger log = LoggerFactory.getLogger(ShippingEventListener.class);
    private final OrderRepository orderRepository;

    @KafkaListener(topics = "shipping-events", groupId = "order-service")
    @Transactional
    public void handleShippingEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "SHIPMENT_CREATED" -> handleShipmentCreated(event);
            case "SHIPMENT_DELIVERED" -> handleShipmentDelivered(event);
            default -> log.debug("Ignoring shipping event type: {}", event.eventType());
        }
    }

    @SuppressWarnings("unchecked")
    private void handleShipmentCreated(IntegrationEvent event) {
        Map<String, Object> payload = (Map<String, Object>) event.payload();
        String orderId = (String) payload.get("orderId");
        log.info("Shipment created for order: {}", orderId);
        orderRepository.findById(UUID.fromString(orderId)).ifPresent(order -> {
            order.setStatus(OrderStatus.SHIPPED);
            orderRepository.save(order);
        });
    }

    @SuppressWarnings("unchecked")
    private void handleShipmentDelivered(IntegrationEvent event) {
        Map<String, Object> payload = (Map<String, Object>) event.payload();
        String orderId = (String) payload.get("orderId");
        log.info("Shipment delivered for order: {}", orderId);
        orderRepository.findById(UUID.fromString(orderId)).ifPresent(order -> {
            order.setStatus(OrderStatus.DELIVERED);
            orderRepository.save(order);
        });
    }
}

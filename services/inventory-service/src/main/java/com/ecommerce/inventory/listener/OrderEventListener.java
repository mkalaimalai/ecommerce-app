package com.ecommerce.inventory.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.inventory.event.InventoryEventPublisher;
import com.ecommerce.inventory.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);
    private final InventoryRepository inventoryRepository;
    private final InventoryEventPublisher inventoryEventPublisher;

    public OrderEventListener(InventoryRepository inventoryRepository, InventoryEventPublisher inventoryEventPublisher) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryEventPublisher = inventoryEventPublisher;
    }

    @KafkaListener(topics = "order-events", groupId = "inventory-service")
    @Transactional
    public void handleOrderEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "ORDER_CANCELLED" -> handleOrderCancelled(event);
            default -> log.debug("Ignoring order event type: {}", event.eventType());
        }
    }

    private void handleOrderCancelled(IntegrationEvent event) {
        String orderId = (String) event.payloadAsMap().get("orderId");
        log.info("Order cancelled, releasing reserved stock for order: {}", orderId);
    }
}

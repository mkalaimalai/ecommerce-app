package com.ecommerce.inventory.event;

import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.inventory.domain.InventoryItem;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class InventoryEventPublisher {

    private static final String TOPIC = "inventory-events";
    private final EventPublisher eventPublisher;

    public InventoryEventPublisher(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publishStockReserved(InventoryItem item, String orderId, int quantity) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("STOCK_RESERVED")
                .aggregateId(item.getProductId().toString())
                .aggregateType("InventoryItem")
                .payload(Map.of(
                        "productId", item.getProductId().toString(),
                        "orderId", orderId,
                        "quantity", quantity,
                        "availableAfter", item.getQuantityAvailable()
                ))
                .build();
        eventPublisher.publish(TOPIC, item.getProductId().toString(), event);
    }

    public void publishStockReleased(InventoryItem item, String orderId, int quantity) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("STOCK_RELEASED")
                .aggregateId(item.getProductId().toString())
                .aggregateType("InventoryItem")
                .payload(Map.of(
                        "productId", item.getProductId().toString(),
                        "orderId", orderId,
                        "quantity", quantity,
                        "availableAfter", item.getQuantityAvailable()
                ))
                .build();
        eventPublisher.publish(TOPIC, item.getProductId().toString(), event);
    }

    public void publishLowStock(InventoryItem item) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("LOW_STOCK_ALERT")
                .aggregateId(item.getProductId().toString())
                .aggregateType("InventoryItem")
                .payload(Map.of(
                        "productId", item.getProductId().toString(),
                        "sku", item.getSku(),
                        "quantityAvailable", item.getQuantityAvailable(),
                        "reorderLevel", item.getReorderLevel()
                ))
                .build();
        eventPublisher.publish(TOPIC, item.getProductId().toString(), event);
    }
}

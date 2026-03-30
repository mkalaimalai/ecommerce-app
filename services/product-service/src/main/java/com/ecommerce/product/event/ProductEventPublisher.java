package com.ecommerce.product.event;

import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.product.domain.Product;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class ProductEventPublisher {

    private static final String TOPIC = "product-events";
    private final EventPublisher eventPublisher;

    public ProductEventPublisher(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publishProductCreated(Product product) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("PRODUCT_CREATED")
                .aggregateId(product.getId().toString())
                .aggregateType("Product")
                .occurredOn(Instant.now())
                .payload(Map.of(
                        "productId", product.getId().toString(),
                        "name", product.getName(),
                        "description", product.getDescription() != null ? product.getDescription() : "",
                        "sku", product.getSku(),
                        "price", product.getPrice().toString(),
                        "active", product.isActive()
                ))
                .build();
        eventPublisher.publish(TOPIC, product.getId().toString(), event);
    }

    public void publishProductUpdated(Product product) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("PRODUCT_UPDATED")
                .aggregateId(product.getId().toString())
                .aggregateType("Product")
                .occurredOn(Instant.now())
                .payload(Map.of(
                        "productId", product.getId().toString(),
                        "name", product.getName(),
                        "description", product.getDescription() != null ? product.getDescription() : "",
                        "price", product.getPrice().toString(),
                        "active", product.isActive()
                ))
                .build();
        eventPublisher.publish(TOPIC, product.getId().toString(), event);
    }

    public void publishProductDeleted(Product product) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("PRODUCT_DELETED")
                .aggregateId(product.getId().toString())
                .aggregateType("Product")
                .occurredOn(Instant.now())
                .payload(Map.of(
                        "productId", product.getId().toString(),
                        "name", product.getName()
                ))
                .build();
        eventPublisher.publish(TOPIC, product.getId().toString(), event);
    }
}

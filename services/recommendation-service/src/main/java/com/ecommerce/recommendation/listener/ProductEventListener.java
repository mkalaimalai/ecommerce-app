package com.ecommerce.recommendation.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class ProductEventListener {

    private static final Logger log = LoggerFactory.getLogger(ProductEventListener.class);

    @KafkaListener(topics = "product-events", groupId = "recommendation-service")
    public void handleProductEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "PRODUCT_CREATED" -> log.info("New product available for recommendations: {}", event.payloadAsMap().get("productId"));
            case "PRODUCT_UPDATED" -> log.info("Product updated, refreshing recommendations: {}", event.payloadAsMap().get("productId"));
            case "PRODUCT_DELETED" -> log.info("Product removed from recommendations: {}", event.payloadAsMap().get("productId"));
            default -> log.debug("Ignoring product event type: {}", event.eventType());
        }
    }
}

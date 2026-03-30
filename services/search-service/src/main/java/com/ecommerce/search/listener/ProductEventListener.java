package com.ecommerce.search.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.search.domain.SearchableProduct;
import com.ecommerce.search.repository.SearchableProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class ProductEventListener {

    private final SearchableProductRepository searchableProductRepository;

    @KafkaListener(topics = "product-events", groupId = "search-service")
    @Transactional
    public void handleProductEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "PRODUCT_CREATED", "PRODUCT_UPDATED" -> indexProduct(event);
            case "PRODUCT_DELETED" -> removeProduct(event);
            default -> log.debug("Ignoring product event type: {}", event.eventType());
        }
    }

    private void indexProduct(IntegrationEvent event) {
        String productId = (String) event.payloadAsMap().get("productId");
        log.info("Indexing product: {}", productId);

        UUID pid = UUID.fromString(productId);
        SearchableProduct product = searchableProductRepository.findByProductId(pid)
                .orElse(new SearchableProduct());

        product.setProductId(pid);
        product.setName((String) event.payloadAsMap().get("name"));
        product.setDescription((String) event.payloadAsMap().get("description"));
        if (event.payloadAsMap().get("price") != null) {
            product.setPrice(new java.math.BigDecimal((String) event.payloadAsMap().get("price")));
        }
        Object active = event.payloadAsMap().get("active");
        product.setActive(active == null || Boolean.TRUE.equals(active));
        product.setIndexedAt(Instant.now());

        searchableProductRepository.save(product);
        log.info("Product indexed: {}", productId);
    }

    private void removeProduct(IntegrationEvent event) {
        String productId = (String) event.payloadAsMap().get("productId");
        log.info("Removing product from index: {}", productId);
        searchableProductRepository.deleteByProductId(UUID.fromString(productId));
    }
}

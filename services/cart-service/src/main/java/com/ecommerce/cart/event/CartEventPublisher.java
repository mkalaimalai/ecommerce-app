package com.ecommerce.cart.event;

import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.cart.domain.Cart;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class CartEventPublisher {

    private static final String TOPIC = "cart-events";
    private final EventPublisher eventPublisher;

    public CartEventPublisher(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publishCartCheckedOut(Cart cart) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("CART_CHECKED_OUT")
                .aggregateId(cart.getId().toString())
                .aggregateType("Cart")
                .occurredOn(Instant.now())
                .payload(Map.of(
                        "cartId", cart.getId().toString(),
                        "userId", cart.getUserId().toString(),
                        "itemCount", cart.getItems().size()
                ))
                .build();
        eventPublisher.publish(TOPIC, cart.getUserId().toString(), event);
    }
}

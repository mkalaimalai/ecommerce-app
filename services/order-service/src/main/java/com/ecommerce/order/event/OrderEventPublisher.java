package com.ecommerce.order.event;

import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.order.domain.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    private static final String TOPIC = "order-events";
    private final EventPublisher eventPublisher;

    public void publishOrderCreated(Order order) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("ORDER_CREATED")
                .aggregateId(order.getId().toString())
                .aggregateType("Order")
                .payload(Map.of(
                        "orderId", order.getId().toString(),
                        "userId", order.getUserId().toString(),
                        "orderNumber", order.getOrderNumber(),
                        "totalAmount", order.getTotalAmount().toString(),
                        "shippingAddress", order.getShippingAddress(),
                        "status", order.getStatus().name(),
                        "itemCount", order.getItems().size()
                ))
                .build();
        eventPublisher.publish(TOPIC, order.getId().toString(), event);
    }

    public void publishOrderCancelled(Order order) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("ORDER_CANCELLED")
                .aggregateId(order.getId().toString())
                .aggregateType("Order")
                .payload(Map.of(
                        "orderId", order.getId().toString(),
                        "userId", order.getUserId().toString(),
                        "orderNumber", order.getOrderNumber(),
                        "totalAmount", order.getTotalAmount().toString()
                ))
                .build();
        eventPublisher.publish(TOPIC, order.getId().toString(), event);
    }

    public void publishOrderStatusChanged(Order order) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("ORDER_STATUS_CHANGED")
                .aggregateId(order.getId().toString())
                .aggregateType("Order")
                .payload(Map.of(
                        "orderId", order.getId().toString(),
                        "userId", order.getUserId().toString(),
                        "orderNumber", order.getOrderNumber(),
                        "status", order.getStatus().name()
                ))
                .build();
        eventPublisher.publish(TOPIC, order.getId().toString(), event);
    }
}

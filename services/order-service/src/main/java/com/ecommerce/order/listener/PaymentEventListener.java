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
public class PaymentEventListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventListener.class);
    private final OrderRepository orderRepository;

    @KafkaListener(topics = "payment-events", groupId = "order-service")
    @Transactional
    public void handlePaymentEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "PAYMENT_COMPLETED" -> handlePaymentCompleted(event);
            case "PAYMENT_FAILED" -> handlePaymentFailed(event);
            default -> log.debug("Ignoring payment event type: {}", event.eventType());
        }
    }

    @SuppressWarnings("unchecked")
    private void handlePaymentCompleted(IntegrationEvent event) {
        Map<String, Object> payload = (Map<String, Object>) event.payload();
        String orderId = (String) payload.get("orderId");
        log.info("Payment completed for order: {}", orderId);
        orderRepository.findById(UUID.fromString(orderId)).ifPresent(order -> {
            order.setStatus(OrderStatus.PAID);
            String paymentId = (String) payload.get("paymentId");
            if (paymentId != null) {
                order.setPaymentId(UUID.fromString(paymentId));
            }
            orderRepository.save(order);
            log.info("Order {} status updated to PAID", orderId);
        });
    }

    @SuppressWarnings("unchecked")
    private void handlePaymentFailed(IntegrationEvent event) {
        Map<String, Object> payload = (Map<String, Object>) event.payload();
        String orderId = (String) payload.get("orderId");
        log.info("Payment failed for order: {}", orderId);
        orderRepository.findById(UUID.fromString(orderId)).ifPresent(order -> {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            log.info("Order {} cancelled due to payment failure", orderId);
        });
    }
}

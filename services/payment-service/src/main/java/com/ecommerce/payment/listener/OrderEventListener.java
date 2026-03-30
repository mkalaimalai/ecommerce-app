package com.ecommerce.payment.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentMethod;
import com.ecommerce.payment.domain.PaymentStatus;
import com.ecommerce.payment.event.PaymentEventPublisher;
import com.ecommerce.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);
    private final PaymentRepository paymentRepository;
    private final PaymentEventPublisher paymentEventPublisher;

    @KafkaListener(topics = "order-events", groupId = "payment-service")
    @Transactional
    public void handleOrderEvent(IntegrationEvent event) {
        switch (event.eventType()) {
            case "ORDER_CREATED" -> handleOrderCreated(event);
            case "ORDER_CANCELLED" -> handleOrderCancelled(event);
            default -> log.debug("Ignoring order event type: {}", event.eventType());
        }
    }

    @SuppressWarnings("unchecked")
    private void handleOrderCreated(IntegrationEvent event) {
        Map<String, Object> payload = (Map<String, Object>) event.payload();
        String orderId = (String) payload.get("orderId");
        String userId = (String) payload.get("userId");
        String totalAmount = (String) payload.get("totalAmount");
        log.info("Processing payment for new order: {}", orderId);

        Payment payment = new Payment();
        payment.setOrderId(UUID.fromString(orderId));
        payment.setUserId(UUID.fromString(userId));
        payment.setAmount(new BigDecimal(totalAmount));
        payment.setCurrency("USD");
        payment.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setTransactionId("TXN-" + System.currentTimeMillis());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        Payment saved = paymentRepository.save(payment);
        paymentEventPublisher.publishPaymentCompleted(saved);
        log.info("Payment completed for order: {}", orderId);
    }

    @SuppressWarnings("unchecked")
    private void handleOrderCancelled(IntegrationEvent event) {
        Map<String, Object> payload = (Map<String, Object>) event.payload();
        String orderId = (String) payload.get("orderId");
        log.info("Order cancelled, checking for refund: {}", orderId);
        paymentRepository.findByOrderId(UUID.fromString(orderId)).ifPresent(payment -> {
            if (payment.getStatus() == PaymentStatus.COMPLETED) {
                payment.setStatus(PaymentStatus.REFUNDED);
                payment.setUpdatedAt(LocalDateTime.now());
                Payment saved = paymentRepository.save(payment);
                paymentEventPublisher.publishPaymentRefunded(saved);
                log.info("Payment refunded for cancelled order: {}", orderId);
            }
        });
    }
}

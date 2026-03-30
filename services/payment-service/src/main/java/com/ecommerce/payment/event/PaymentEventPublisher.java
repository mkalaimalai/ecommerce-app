package com.ecommerce.payment.event;

import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.payment.domain.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {

    private static final String TOPIC = "payment-events";
    private final EventPublisher eventPublisher;

    public void publishPaymentCompleted(Payment payment) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("PAYMENT_COMPLETED")
                .aggregateId(payment.getId().toString())
                .aggregateType("Payment")
                .payload(Map.of(
                        "paymentId", payment.getId().toString(),
                        "orderId", payment.getOrderId().toString(),
                        "userId", payment.getUserId().toString(),
                        "amount", payment.getAmount().toString(),
                        "transactionId", payment.getTransactionId()
                ))
                .build();
        eventPublisher.publish(TOPIC, payment.getOrderId().toString(), event);
    }

    public void publishPaymentFailed(Payment payment) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("PAYMENT_FAILED")
                .aggregateId(payment.getId().toString())
                .aggregateType("Payment")
                .payload(Map.of(
                        "paymentId", payment.getId().toString(),
                        "orderId", payment.getOrderId().toString(),
                        "userId", payment.getUserId().toString(),
                        "amount", payment.getAmount().toString(),
                        "failureReason", payment.getFailureReason() != null ? payment.getFailureReason() : "Unknown"
                ))
                .build();
        eventPublisher.publish(TOPIC, payment.getOrderId().toString(), event);
    }

    public void publishPaymentRefunded(Payment payment) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("PAYMENT_REFUNDED")
                .aggregateId(payment.getId().toString())
                .aggregateType("Payment")
                .payload(Map.of(
                        "paymentId", payment.getId().toString(),
                        "orderId", payment.getOrderId().toString(),
                        "userId", payment.getUserId().toString(),
                        "amount", payment.getAmount().toString()
                ))
                .build();
        eventPublisher.publish(TOPIC, payment.getOrderId().toString(), event);
    }
}

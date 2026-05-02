package com.ecommerce.order.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentEventListenerContractTest {

    @Mock private OrderRepository orderRepository;

    @InjectMocks
    private PaymentEventListener listener;

    private UUID orderId;
    private UUID paymentId;
    private Order order;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        paymentId = UUID.randomUUID();
        order = new Order();
        order.setId(orderId);
        order.setStatus(OrderStatus.PENDING);
    }

    @Test
    @DisplayName("PAYMENT_COMPLETED event → order status becomes PAID")
    void paymentCompletedShouldUpdateOrderToPaid() {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("PAYMENT_COMPLETED")
                .aggregateId(orderId.toString())
                .payload(Map.of("orderId", orderId.toString(), "paymentId", paymentId.toString()))
                .build();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        listener.handlePaymentEvent(event);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(order.getPaymentId()).isEqualTo(paymentId);
        verify(orderRepository).save(order);
    }

    @Test
    @DisplayName("PAYMENT_FAILED event → order status becomes CANCELLED")
    void paymentFailedShouldCancelOrder() {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("PAYMENT_FAILED")
                .aggregateId(orderId.toString())
                .payload(Map.of("orderId", orderId.toString(), "reason", "Insufficient funds"))
                .build();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        listener.handlePaymentEvent(event);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        verify(orderRepository).save(order);
    }

    @Test
    @DisplayName("Unknown event type → no action taken")
    void unknownEventShouldBeIgnored() {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("UNKNOWN_EVENT")
                .aggregateId(orderId.toString())
                .payload(Map.of("orderId", orderId.toString()))
                .build();

        listener.handlePaymentEvent(event);

        verify(orderRepository, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }
}

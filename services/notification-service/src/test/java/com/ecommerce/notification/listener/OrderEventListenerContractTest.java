package com.ecommerce.notification.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.notification.domain.Notification;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.domain.NotificationType;
import com.ecommerce.notification.repository.NotificationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderEventListenerContractTest {

    @Mock private NotificationRepository notificationRepository;

    @InjectMocks
    private OrderEventListener listener;

    @Test
    @DisplayName("ORDER_CREATED event → notification created with ORDER_CONFIRMATION type")
    void orderCreatedShouldCreateNotification() {
        UUID userId = UUID.randomUUID();
        IntegrationEvent event = new IntegrationEvent(
                UUID.randomUUID().toString(),
                "ORDER_CREATED",
                Map.of("userId", userId.toString(), "orderNumber", "ORD-123"),
                Instant.now()
        );
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        listener.handleOrderEvent(event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());

        Notification saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getType()).isEqualTo(NotificationType.ORDER_CONFIRMATION);
        assertThat(saved.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(saved.getSubject()).isEqualTo("Order Confirmation");
        assertThat(saved.getMessage()).contains("ORD-123");
    }

    @Test
    @DisplayName("ORDER_CANCELLED event → cancellation notification created")
    void orderCancelledShouldCreateCancellationNotification() {
        UUID userId = UUID.randomUUID();
        IntegrationEvent event = new IntegrationEvent(
                UUID.randomUUID().toString(),
                "ORDER_CANCELLED",
                Map.of("userId", userId.toString(), "orderNumber", "ORD-456"),
                Instant.now()
        );
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        listener.handleOrderEvent(event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getSubject()).isEqualTo("Order Cancelled");
    }

    @Test
    @DisplayName("Unknown event type → ignored")
    void unknownEventShouldBeIgnored() {
        IntegrationEvent event = new IntegrationEvent(
                UUID.randomUUID().toString(),
                "UNKNOWN_EVENT",
                Map.of(),
                Instant.now()
        );

        listener.handleOrderEvent(event);

        verifyNoInteractions(notificationRepository);
    }
}

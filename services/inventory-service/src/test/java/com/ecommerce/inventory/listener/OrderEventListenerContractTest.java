package com.ecommerce.inventory.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.inventory.event.InventoryEventPublisher;
import com.ecommerce.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderEventListenerContractTest {

    @Mock private InventoryRepository inventoryRepository;
    @Mock private InventoryEventPublisher inventoryEventPublisher;

    @InjectMocks
    private OrderEventListener listener;

    @Test
    @DisplayName("ORDER_CANCELLED event → should log stock release (stub implementation)")
    void orderCancelledShouldLogRelease() {
        UUID orderId = UUID.randomUUID();
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("ORDER_CANCELLED")
                .payload(Map.of("orderId", orderId.toString()))
                .build();

        // Currently the listener only logs - no exception means contract fulfilled
        listener.handleOrderEvent(event);
    }

    @Test
    @DisplayName("Unknown event type → should be ignored")
    void unknownEventShouldBeIgnored() {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventType("UNKNOWN_EVENT")
                .payload(Map.of("orderId", UUID.randomUUID().toString()))
                .build();

        listener.handleOrderEvent(event);

        verifyNoInteractions(inventoryRepository);
    }
}

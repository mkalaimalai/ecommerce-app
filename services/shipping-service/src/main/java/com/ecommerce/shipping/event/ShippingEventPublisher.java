package com.ecommerce.shipping.event;

import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.shipping.domain.Shipment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ShippingEventPublisher {

    private static final String TOPIC = "shipping-events";
    private final EventPublisher eventPublisher;

    public void publishShipmentCreated(Shipment shipment) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("SHIPMENT_CREATED")
                .aggregateId(shipment.getId().toString())
                .aggregateType("Shipment")
                .occurredOn(Instant.now())
                .payload(Map.of(
                        "shipmentId", shipment.getId().toString(),
                        "orderId", shipment.getOrderId().toString(),
                        "trackingNumber", shipment.getTrackingNumber(),
                        "carrier", shipment.getCarrier(),
                        "status", shipment.getStatus().name()
                ))
                .build();
        eventPublisher.publish(TOPIC, shipment.getOrderId().toString(), event);
    }

    public void publishShipmentDelivered(Shipment shipment) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("SHIPMENT_DELIVERED")
                .aggregateId(shipment.getId().toString())
                .aggregateType("Shipment")
                .occurredOn(Instant.now())
                .payload(Map.of(
                        "shipmentId", shipment.getId().toString(),
                        "orderId", shipment.getOrderId().toString(),
                        "trackingNumber", shipment.getTrackingNumber()
                ))
                .build();
        eventPublisher.publish(TOPIC, shipment.getOrderId().toString(), event);
    }

    public void publishShipmentStatusChanged(Shipment shipment) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("SHIPMENT_STATUS_CHANGED")
                .aggregateId(shipment.getId().toString())
                .aggregateType("Shipment")
                .occurredOn(Instant.now())
                .payload(Map.of(
                        "shipmentId", shipment.getId().toString(),
                        "orderId", shipment.getOrderId().toString(),
                        "trackingNumber", shipment.getTrackingNumber(),
                        "status", shipment.getStatus().name()
                ))
                .build();
        eventPublisher.publish(TOPIC, shipment.getOrderId().toString(), event);
    }
}

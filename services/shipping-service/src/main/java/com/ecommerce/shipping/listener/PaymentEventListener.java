package com.ecommerce.shipping.listener;

import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.shipping.domain.Shipment;
import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.domain.ShippingMethod;
import com.ecommerce.shipping.event.ShippingEventPublisher;
import com.ecommerce.shipping.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class PaymentEventListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventListener.class);
    private final ShipmentRepository shipmentRepository;
    private final ShippingEventPublisher shippingEventPublisher;

    @KafkaListener(topics = "payment-events", groupId = "shipping-service")
    @Transactional
    public void handlePaymentEvent(IntegrationEvent event) {
        if ("PAYMENT_COMPLETED".equals(event.eventType())) {
            handlePaymentCompleted(event);
        }
    }

    private void handlePaymentCompleted(IntegrationEvent event) {
        String orderId = (String) event.payloadAsMap().get("orderId");
        log.info("Payment completed, creating shipment for order: {}", orderId);

        if (shipmentRepository.findByOrderId(UUID.fromString(orderId)).isPresent()) {
            log.info("Shipment already exists for order: {}", orderId);
            return;
        }

        Shipment shipment = new Shipment();
        shipment.setOrderId(UUID.fromString(orderId));
        shipment.setTrackingNumber("TRK-" + System.currentTimeMillis() + "-" + ThreadLocalRandom.current().nextInt(1000, 9999));
        shipment.setCarrier("Standard Carrier");
        shipment.setShippingMethod(ShippingMethod.STANDARD);
        shipment.setStatus(ShipmentStatus.PENDING);
        shipment.setOriginAddress("Warehouse, 123 Logistics Blvd");
        shipment.setDestinationAddress("Customer Address");
        shipment.setEstimatedDelivery(LocalDate.now().plusDays(7));
        shipment.setShippingCost(new BigDecimal("9.99"));
        shipment.setCreatedAt(LocalDateTime.now());
        shipment.setUpdatedAt(LocalDateTime.now());

        Shipment saved = shipmentRepository.save(shipment);
        shippingEventPublisher.publishShipmentCreated(saved);
        log.info("Shipment created for order: {} with tracking: {}", orderId, saved.getTrackingNumber());
    }
}

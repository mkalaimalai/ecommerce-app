package com.ecommerce.shipping.service;

import com.ecommerce.shipping.domain.Shipment;
import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.domain.ShippingMethod;
import com.ecommerce.shipping.dto.CreateShipmentRequest;
import com.ecommerce.shipping.dto.ShipmentResponse;
import com.ecommerce.shipping.dto.UpdateShipmentStatusRequest;
import com.ecommerce.shipping.event.ShippingEventPublisher;
import com.ecommerce.shipping.exception.ShipmentNotFoundException;
import com.ecommerce.shipping.repository.ShipmentRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShippingServiceTest {

    @Mock private ShipmentRepository shipmentRepository;
    @Mock private ShippingEventPublisher shippingEventPublisher;
    @Spy private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private ShippingService shippingService;

    private UUID shipmentId;
    private UUID orderId;
    private Shipment sampleShipment;

    @BeforeEach
    void setUp() {
        shippingService.initMetrics();
        shipmentId = UUID.randomUUID();
        orderId = UUID.randomUUID();
        sampleShipment = createSampleShipment();
    }

    @Nested
    @DisplayName("createShipment")
    class CreateShipment {
        @Test
        @DisplayName("should create shipment with tracking number and estimated delivery")
        void shouldCreateShipment() {
            var request = new CreateShipmentRequest(orderId, "FedEx", ShippingMethod.STANDARD,
                    "Origin", "Destination", new BigDecimal("9.99"));
            when(shipmentRepository.save(any(Shipment.class))).thenAnswer(inv -> {
                Shipment s = inv.getArgument(0);
                s.setId(shipmentId);
                s.setCreatedAt(LocalDateTime.now());
                s.setUpdatedAt(LocalDateTime.now());
                return s;
            });

            ShipmentResponse response = shippingService.createShipment(request);

            assertThat(response.trackingNumber()).startsWith("SHIP-");
            assertThat(response.status()).isEqualTo(ShipmentStatus.PENDING);
            assertThat(response.estimatedDelivery()).isNotNull();
            verify(shippingEventPublisher).publishShipmentCreated(any(Shipment.class));
        }
    }

    @Nested
    @DisplayName("updateShipmentStatus")
    class UpdateShipmentStatus {
        @Test
        @DisplayName("should update status to DELIVERED and set actual delivery date")
        void shouldUpdateStatusToDelivered() {
            when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(sampleShipment));
            when(shipmentRepository.save(any())).thenReturn(sampleShipment);
            var request = new UpdateShipmentStatusRequest(ShipmentStatus.DELIVERED, null);

            ShipmentResponse response = shippingService.updateShipmentStatus(shipmentId, request);

            assertThat(sampleShipment.getStatus()).isEqualTo(ShipmentStatus.DELIVERED);
            assertThat(sampleShipment.getActualDelivery()).isEqualTo(LocalDate.now());
            verify(shippingEventPublisher).publishShipmentDelivered(any(Shipment.class));
        }

        @Test
        @DisplayName("should throw when shipment not found")
        void shouldThrowWhenNotFound() {
            when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> shippingService.updateShipmentStatus(shipmentId,
                    new UpdateShipmentStatusRequest(ShipmentStatus.IN_TRANSIT, null)))
                    .isInstanceOf(ShipmentNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getShipmentById")
    class GetShipmentById {
        @Test
        @DisplayName("should return shipment when found")
        void shouldReturnShipment() {
            when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(sampleShipment));

            ShipmentResponse response = shippingService.getShipmentById(shipmentId);

            assertThat(response.id()).isEqualTo(shipmentId);
        }
    }

    private Shipment createSampleShipment() {
        Shipment shipment = new Shipment();
        shipment.setId(shipmentId);
        shipment.setOrderId(orderId);
        shipment.setTrackingNumber("SHIP-12345");
        shipment.setCarrier("FedEx");
        shipment.setShippingMethod(ShippingMethod.STANDARD);
        shipment.setStatus(ShipmentStatus.PENDING);
        shipment.setOriginAddress("Origin");
        shipment.setDestinationAddress("Destination");
        shipment.setShippingCost(new BigDecimal("9.99"));
        shipment.setEstimatedDelivery(LocalDate.now().plusDays(7));
        shipment.setCreatedAt(LocalDateTime.now());
        shipment.setUpdatedAt(LocalDateTime.now());
        return shipment;
    }
}

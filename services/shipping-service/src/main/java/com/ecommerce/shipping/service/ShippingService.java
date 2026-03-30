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
import io.micrometer.core.instrument.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
@RequiredArgsConstructor
public class ShippingService {

    private final ShipmentRepository shipmentRepository;
    private final ShippingEventPublisher shippingEventPublisher;
    private final MeterRegistry meterRegistry;

    @PostConstruct
    void initMetrics() {
        for (ShipmentStatus status : ShipmentStatus.values()) {
            meterRegistry.gauge("shipments_by_status",
                    List.of(Tag.of("status", status.name())),
                    shipmentRepository, repo -> repo.countByStatus(status));
        }
    }

    public ShipmentResponse createShipment(CreateShipmentRequest request) {
        Shipment shipment = new Shipment();
        shipment.setOrderId(request.orderId());
        shipment.setTrackingNumber(generateTrackingNumber());
        shipment.setCarrier(request.carrier());
        shipment.setShippingMethod(request.shippingMethod());
        shipment.setStatus(ShipmentStatus.PENDING);
        shipment.setOriginAddress(request.originAddress());
        shipment.setDestinationAddress(request.destinationAddress());
        shipment.setShippingCost(request.shippingCost());
        shipment.setEstimatedDelivery(calculateEstimatedDelivery(request.shippingMethod()));

        Shipment saved = shipmentRepository.save(shipment);
        shippingEventPublisher.publishShipmentCreated(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentById(UUID id) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ShipmentNotFoundException("Shipment not found with id: " + id));
        return toResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentByOrderId(UUID orderId) {
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ShipmentNotFoundException("Shipment not found for order: " + orderId));
        return toResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentByTrackingNumber(String trackingNumber) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ShipmentNotFoundException("Shipment not found with tracking: " + trackingNumber));
        return toResponse(shipment);
    }

    public ShipmentResponse updateShipmentStatus(UUID id, UpdateShipmentStatusRequest request) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ShipmentNotFoundException("Shipment not found with id: " + id));

        shipment.setStatus(request.status());
        if (request.actualDelivery() != null) {
            shipment.setActualDelivery(request.actualDelivery());
        }
        if (request.status() == ShipmentStatus.DELIVERED && shipment.getActualDelivery() == null) {
            shipment.setActualDelivery(LocalDate.now());
        }

        Shipment saved = shipmentRepository.save(shipment);
        shippingEventPublisher.publishShipmentStatusChanged(saved);
        if (saved.getStatus() == ShipmentStatus.DELIVERED) {
            shippingEventPublisher.publishShipmentDelivered(saved);
        }
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<ShipmentResponse> getShipmentsByStatus(ShipmentStatus status, Pageable pageable) {
        return shipmentRepository.findByStatus(status, pageable).map(this::toResponse);
    }

    private String generateTrackingNumber() {
        return "SHIP-" + System.currentTimeMillis() + "-" + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    private LocalDate calculateEstimatedDelivery(ShippingMethod method) {
        return switch (method) {
            case SAME_DAY -> LocalDate.now();
            case OVERNIGHT -> LocalDate.now().plusDays(1);
            case EXPRESS -> LocalDate.now().plusDays(3);
            case STANDARD -> LocalDate.now().plusDays(7);
        };
    }

    private ShipmentResponse toResponse(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getOrderId(),
                shipment.getTrackingNumber(),
                shipment.getCarrier(),
                shipment.getShippingMethod(),
                shipment.getStatus(),
                shipment.getOriginAddress(),
                shipment.getDestinationAddress(),
                shipment.getEstimatedDelivery(),
                shipment.getActualDelivery(),
                shipment.getShippingCost(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt()
        );
    }
}

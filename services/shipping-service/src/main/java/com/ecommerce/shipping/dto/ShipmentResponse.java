package com.ecommerce.shipping.dto;

import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.domain.ShippingMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShipmentResponse(
        UUID id,
        UUID orderId,
        String trackingNumber,
        String carrier,
        ShippingMethod shippingMethod,
        ShipmentStatus status,
        String originAddress,
        String destinationAddress,
        LocalDate estimatedDelivery,
        LocalDate actualDelivery,
        BigDecimal shippingCost,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

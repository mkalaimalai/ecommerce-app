package com.ecommerce.shipping.dto;

import com.ecommerce.shipping.domain.ShippingMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateShipmentRequest(
        @NotNull UUID orderId,
        @NotBlank String carrier,
        @NotNull ShippingMethod shippingMethod,
        @NotBlank String originAddress,
        @NotBlank String destinationAddress,
        @NotNull @Positive BigDecimal shippingCost
) {}

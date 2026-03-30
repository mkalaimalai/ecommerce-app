package com.ecommerce.shipping.dto;

import com.ecommerce.shipping.domain.ShipmentStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateShipmentStatusRequest(
        @NotNull ShipmentStatus status,
        LocalDate actualDelivery
) {}

package com.ecommerce.inventory.dto;

import com.ecommerce.inventory.domain.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record StockUpdateRequest(
        @NotNull(message = "Product ID is required")
        UUID productId,

        @Positive(message = "Quantity must be positive")
        int quantity,

        @NotNull(message = "Movement type is required")
        MovementType movementType,

        String reason
) {
}

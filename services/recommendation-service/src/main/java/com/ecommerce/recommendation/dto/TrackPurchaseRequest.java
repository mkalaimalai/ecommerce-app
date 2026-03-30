package com.ecommerce.recommendation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TrackPurchaseRequest(
        @NotNull UUID userId,
        @NotNull UUID productId,
        @NotBlank String productName,
        String categoryName
) {
}

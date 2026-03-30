package com.ecommerce.review.dto;

import java.time.Instant;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID productId,
        UUID userId,
        int rating,
        String title,
        String comment,
        boolean verified,
        int helpful,
        Instant createdAt,
        Instant updatedAt
) {
}

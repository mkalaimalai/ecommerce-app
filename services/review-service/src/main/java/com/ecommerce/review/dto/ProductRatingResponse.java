package com.ecommerce.review.dto;

import java.util.UUID;

public record ProductRatingResponse(
        UUID productId,
        double averageRating,
        long totalReviews
) {
}

package com.ecommerce.recommendation.dto;

import java.util.UUID;

public record RecommendationResponse(
        UUID productId,
        String productName,
        String categoryName,
        double score
) {
}

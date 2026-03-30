package com.ecommerce.search.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SearchableProductResponse(
        UUID productId,
        String name,
        String description,
        String categoryName,
        BigDecimal price,
        String imageUrl
) {
}

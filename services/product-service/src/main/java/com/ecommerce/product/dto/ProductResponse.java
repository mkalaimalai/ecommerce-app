package com.ecommerce.product.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        UUID categoryId,
        String categoryName,
        String imageUrl,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}

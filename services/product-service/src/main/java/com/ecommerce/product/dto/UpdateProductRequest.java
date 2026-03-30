package com.ecommerce.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductRequest(
        String name,
        String description,
        BigDecimal price,
        UUID categoryId,
        String imageUrl
) {}

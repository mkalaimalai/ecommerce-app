package com.ecommerce.search.dto;

import java.math.BigDecimal;

public record SearchRequest(
        String query,
        String category,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        int page,
        int size
) {
    public SearchRequest {
        if (page < 0) page = 0;
        if (size <= 0) size = 20;
    }
}

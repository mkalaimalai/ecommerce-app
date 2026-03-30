package com.ecommerce.search.dto;

import java.util.List;

public record SearchResponse(
        List<SearchableProductResponse> products,
        long totalElements,
        int totalPages,
        int currentPage
) {
}

package com.ecommerce.search.service;

import com.ecommerce.search.domain.SearchableProduct;
import com.ecommerce.search.dto.SearchRequest;
import com.ecommerce.search.dto.SearchResponse;
import com.ecommerce.search.dto.SearchableProductResponse;
import com.ecommerce.search.repository.SearchableProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final SearchableProductRepository productRepository;

    @Transactional(readOnly = true)
    public SearchResponse search(SearchRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size());
        Page<SearchableProduct> results;

        if (request.query() != null && !request.query().isBlank()) {
            results = productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    request.query(), request.query(), pageable);
        } else if (request.category() != null && !request.category().isBlank()) {
            results = productRepository.findByCategoryNameIgnoreCase(request.category(), pageable);
        } else if (request.minPrice() != null && request.maxPrice() != null) {
            results = productRepository.findByPriceBetween(request.minPrice(), request.maxPrice(), pageable);
        } else {
            results = productRepository.findByActiveTrue(pageable);
        }

        return new SearchResponse(
                results.getContent().stream().map(this::toResponse).toList(),
                results.getTotalElements(),
                results.getTotalPages(),
                results.getNumber()
        );
    }

    @Transactional
    public SearchableProductResponse indexProduct(SearchableProduct product) {
        log.info("Indexing product: {}", product.getProductId());
        SearchableProduct existing = productRepository.findByProductId(product.getProductId()).orElse(null);

        if (existing != null) {
            existing.setName(product.getName());
            existing.setDescription(product.getDescription());
            existing.setCategoryName(product.getCategoryName());
            existing.setPrice(product.getPrice());
            existing.setImageUrl(product.getImageUrl());
            existing.setActive(product.isActive());
            return toResponse(productRepository.save(existing));
        }

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void removeProduct(UUID productId) {
        log.info("Removing product from index: {}", productId);
        productRepository.deleteByProductId(productId);
    }

    private SearchableProductResponse toResponse(SearchableProduct product) {
        return new SearchableProductResponse(
                product.getProductId(),
                product.getName(),
                product.getDescription(),
                product.getCategoryName(),
                product.getPrice(),
                product.getImageUrl()
        );
    }
}

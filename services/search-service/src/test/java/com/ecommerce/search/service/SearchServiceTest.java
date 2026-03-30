package com.ecommerce.search.service;

import com.ecommerce.search.domain.SearchableProduct;
import com.ecommerce.search.dto.SearchRequest;
import com.ecommerce.search.dto.SearchResponse;
import com.ecommerce.search.dto.SearchableProductResponse;
import com.ecommerce.search.repository.SearchableProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock private SearchableProductRepository productRepository;

    @InjectMocks
    private SearchService searchService;

    private SearchableProduct sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = new SearchableProduct();
        sampleProduct.setId(UUID.randomUUID());
        sampleProduct.setProductId(UUID.randomUUID());
        sampleProduct.setName("Widget");
        sampleProduct.setDescription("A great widget");
        sampleProduct.setCategoryName("Electronics");
        sampleProduct.setPrice(BigDecimal.TEN);
        sampleProduct.setActive(true);
    }

    @Nested
    @DisplayName("search")
    class Search {
        @Test
        @DisplayName("should search by query text")
        void shouldSearchByQuery() {
            var pageable = PageRequest.of(0, 10);
            Page<SearchableProduct> page = new PageImpl<>(List.of(sampleProduct), pageable, 1);
            when(productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    eq("Widget"), eq("Widget"), any())).thenReturn(page);

            SearchResponse response = searchService.search(new SearchRequest("Widget", null, null, null, 0, 10));

            assertThat(response.totalElements()).isEqualTo(1);
            assertThat(response.products()).hasSize(1);
            assertThat(response.products().get(0).name()).isEqualTo("Widget");
        }

        @Test
        @DisplayName("should search by category when no query")
        void shouldSearchByCategory() {
            var pageable = PageRequest.of(0, 10);
            Page<SearchableProduct> page = new PageImpl<>(List.of(sampleProduct), pageable, 1);
            when(productRepository.findByCategoryNameIgnoreCase(eq("Electronics"), any())).thenReturn(page);

            SearchResponse response = searchService.search(new SearchRequest(null, "Electronics", null, null, 0, 10));

            assertThat(response.products()).hasSize(1);
        }

        @Test
        @DisplayName("should return all active products when no filters")
        void shouldReturnAllWhenNoFilters() {
            var pageable = PageRequest.of(0, 10);
            Page<SearchableProduct> page = new PageImpl<>(List.of(sampleProduct), pageable, 1);
            when(productRepository.findByActiveTrue(any())).thenReturn(page);

            SearchResponse response = searchService.search(new SearchRequest(null, null, null, null, 0, 10));

            assertThat(response.products()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("indexProduct")
    class IndexProduct {
        @Test
        @DisplayName("should index new product")
        void shouldIndexNewProduct() {
            when(productRepository.findByProductId(sampleProduct.getProductId())).thenReturn(Optional.empty());
            when(productRepository.save(any())).thenReturn(sampleProduct);

            SearchableProductResponse response = searchService.indexProduct(sampleProduct);

            assertThat(response.name()).isEqualTo("Widget");
            verify(productRepository).save(sampleProduct);
        }

        @Test
        @DisplayName("should update existing product in index")
        void shouldUpdateExistingProduct() {
            SearchableProduct existing = new SearchableProduct();
            existing.setId(UUID.randomUUID());
            existing.setProductId(sampleProduct.getProductId());
            existing.setName("Old Name");
            when(productRepository.findByProductId(sampleProduct.getProductId())).thenReturn(Optional.of(existing));
            when(productRepository.save(any())).thenReturn(existing);

            searchService.indexProduct(sampleProduct);

            assertThat(existing.getName()).isEqualTo("Widget");
        }
    }
}

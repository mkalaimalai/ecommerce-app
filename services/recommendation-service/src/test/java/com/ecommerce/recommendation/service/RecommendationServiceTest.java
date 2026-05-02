package com.ecommerce.recommendation.service;

import com.ecommerce.recommendation.domain.ProductPurchase;
import com.ecommerce.recommendation.domain.ProductView;
import com.ecommerce.recommendation.dto.RecommendationResponse;
import com.ecommerce.recommendation.dto.TrackPurchaseRequest;
import com.ecommerce.recommendation.dto.TrackViewRequest;
import com.ecommerce.recommendation.repository.ProductPurchaseRepository;
import com.ecommerce.recommendation.repository.ProductViewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock private ProductViewRepository productViewRepository;
    @Mock private ProductPurchaseRepository productPurchaseRepository;

    @InjectMocks
    private RecommendationService recommendationService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("getRecommendations")
    class GetRecommendations {
        @Test
        @DisplayName("should return recommendations based on recent views, excluding purchased products")
        void shouldReturnRecommendations() {
            UUID viewedProductId = UUID.randomUUID();
            UUID purchasedProductId = UUID.randomUUID();

            ProductView view1 = new ProductView();
            view1.setProductId(viewedProductId);
            view1.setProductName("Widget A");
            view1.setCategoryName("Electronics");
            view1.setUserId(userId);

            ProductPurchase purchase = new ProductPurchase();
            purchase.setProductId(purchasedProductId);

            when(productViewRepository.findTop10ByUserIdOrderByViewedAtDesc(userId)).thenReturn(List.of(view1));
            when(productPurchaseRepository.findByUserId(userId)).thenReturn(List.of(purchase));
            when(productViewRepository.findMostViewedProducts(any(PageRequest.class))).thenReturn(Collections.emptyList());

            List<RecommendationResponse> results = recommendationService.getRecommendations(userId, 5);

            assertThat(results).hasSize(1);
            assertThat(results.get(0).productId()).isEqualTo(viewedProductId);
            assertThat(results.get(0).score()).isGreaterThan(0);
        }

        @Test
        @DisplayName("should exclude purchased products from recommendations")
        void shouldExcludePurchasedProducts() {
            UUID productId = UUID.randomUUID();

            ProductView view = new ProductView();
            view.setProductId(productId);
            view.setProductName("Widget");
            view.setCategoryName("Electronics");
            view.setUserId(userId);

            ProductPurchase purchase = new ProductPurchase();
            purchase.setProductId(productId);

            when(productViewRepository.findTop10ByUserIdOrderByViewedAtDesc(userId)).thenReturn(List.of(view));
            when(productPurchaseRepository.findByUserId(userId)).thenReturn(List.of(purchase));
            when(productViewRepository.findMostViewedProducts(any(PageRequest.class))).thenReturn(Collections.emptyList());

            List<RecommendationResponse> results = recommendationService.getRecommendations(userId, 5);

            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("trackView")
    class TrackView {
        @Test
        @DisplayName("should save product view")
        void shouldSaveView() {
            UUID productId = UUID.randomUUID();
            var request = new TrackViewRequest(userId, productId, "Widget", "Electronics");
            when(productViewRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            recommendationService.trackView(request);

            verify(productViewRepository).save(any(ProductView.class));
        }
    }

    @Nested
    @DisplayName("trackPurchase")
    class TrackPurchase {
        @Test
        @DisplayName("should save product purchase")
        void shouldSavePurchase() {
            UUID productId = UUID.randomUUID();
            var request = new TrackPurchaseRequest(userId, productId, "Widget", "Electronics");
            when(productPurchaseRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            recommendationService.trackPurchase(request);

            verify(productPurchaseRepository).save(any(ProductPurchase.class));
        }
    }

    @Nested
    @DisplayName("getPopularProducts")
    class GetPopularProducts {
        @Test
        @DisplayName("should return popular products sorted by view count")
        void shouldReturnPopularProducts() {
            UUID productId = UUID.randomUUID();
            Object[] row = new Object[]{productId, "Popular Widget", "Electronics", 100L};
            when(productViewRepository.findMostViewedProducts(any(PageRequest.class))).thenReturn(List.of(new Object[][]{row}));

            List<RecommendationResponse> results = recommendationService.getPopularProducts(5);

            assertThat(results).hasSize(1);
            assertThat(results.get(0).productName()).isEqualTo("Popular Widget");
        }
    }
}

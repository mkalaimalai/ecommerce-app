package com.ecommerce.recommendation.service;

import com.ecommerce.recommendation.domain.ProductPurchase;
import com.ecommerce.recommendation.domain.ProductView;
import com.ecommerce.recommendation.dto.RecommendationResponse;
import com.ecommerce.recommendation.dto.TrackPurchaseRequest;
import com.ecommerce.recommendation.dto.TrackViewRequest;
import com.ecommerce.recommendation.repository.ProductPurchaseRepository;
import com.ecommerce.recommendation.repository.ProductViewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final ProductViewRepository productViewRepository;
    private final ProductPurchaseRepository productPurchaseRepository;

    @Transactional(readOnly = true)
    public List<RecommendationResponse> getRecommendations(UUID userId, int limit) {
        log.info("Generating recommendations for user: {}", userId);

        // Get recently viewed products
        List<ProductView> recentViews = productViewRepository.findTop10ByUserIdOrderByViewedAtDesc(userId);

        // Get user's purchased product IDs to exclude
        Set<UUID> purchasedProductIds = productPurchaseRepository.findByUserId(userId).stream()
                .map(ProductPurchase::getProductId)
                .collect(Collectors.toSet());

        // Collect categories from recent views
        Set<String> userCategories = recentViews.stream()
                .map(ProductView::getCategoryName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Get popular products
        List<Object[]> popularProducts = productViewRepository.findMostViewedProducts(PageRequest.of(0, limit * 2));

        // Build recommendations: prioritize products in user's viewed categories
        Map<UUID, RecommendationResponse> recommendations = new LinkedHashMap<>();

        // Add recently viewed products with high score
        for (int i = 0; i < recentViews.size() && recommendations.size() < limit; i++) {
            ProductView view = recentViews.get(i);
            if (!purchasedProductIds.contains(view.getProductId()) && !recommendations.containsKey(view.getProductId())) {
                double score = 1.0 - (i * 0.05);
                recommendations.put(view.getProductId(),
                        new RecommendationResponse(view.getProductId(), view.getProductName(), view.getCategoryName(), score));
            }
        }

        // Add popular products from same categories
        for (Object[] row : popularProducts) {
            if (recommendations.size() >= limit) break;
            UUID productId = (UUID) row[0];
            String productName = (String) row[1];
            String categoryName = (String) row[2];
            Long viewCount = (Long) row[3];

            if (!purchasedProductIds.contains(productId) && !recommendations.containsKey(productId)) {
                double score = userCategories.contains(categoryName) ? 0.7 : 0.3;
                score += Math.min(viewCount * 0.01, 0.2);
                recommendations.put(productId,
                        new RecommendationResponse(productId, productName, categoryName, score));
            }
        }

        return new ArrayList<>(recommendations.values()).stream()
                .sorted(Comparator.comparingDouble(RecommendationResponse::score).reversed())
                .limit(limit)
                .toList();
    }

    @Transactional
    public void trackView(TrackViewRequest request) {
        log.info("Tracking view: user={}, product={}", request.userId(), request.productId());
        ProductView view = new ProductView();
        view.setUserId(request.userId());
        view.setProductId(request.productId());
        view.setProductName(request.productName());
        view.setCategoryName(request.categoryName());
        productViewRepository.save(view);
    }

    @Transactional
    public void trackPurchase(TrackPurchaseRequest request) {
        log.info("Tracking purchase: user={}, product={}", request.userId(), request.productId());
        ProductPurchase purchase = new ProductPurchase();
        purchase.setUserId(request.userId());
        purchase.setProductId(request.productId());
        purchase.setProductName(request.productName());
        purchase.setCategoryName(request.categoryName());
        productPurchaseRepository.save(purchase);
    }

    @Transactional(readOnly = true)
    public List<RecommendationResponse> getPopularProducts(int limit) {
        log.info("Getting popular products, limit: {}", limit);
        List<Object[]> popularProducts = productViewRepository.findMostViewedProducts(PageRequest.of(0, limit));

        return popularProducts.stream()
                .map(row -> new RecommendationResponse(
                        (UUID) row[0],
                        (String) row[1],
                        (String) row[2],
                        ((Long) row[3]).doubleValue()
                ))
                .toList();
    }
}

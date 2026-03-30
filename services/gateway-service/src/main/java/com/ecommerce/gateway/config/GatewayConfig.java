package com.ecommerce.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("userService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://user-service"))
                .route("product-service", r -> r
                        .path("/api/products/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("productService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://product-service"))
                .route("category-service", r -> r
                        .path("/api/categories/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("categoryService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://product-service"))
                .route("order-service", r -> r
                        .path("/api/orders/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("orderService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://order-service"))
                .route("payment-service", r -> r
                        .path("/api/payments/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("paymentService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://payment-service"))
                .route("cart-service", r -> r
                        .path("/api/cart/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("cartService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://cart-service"))
                .route("inventory-service", r -> r
                        .path("/api/inventory/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("inventoryService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://inventory-service"))
                .route("review-service", r -> r
                        .path("/api/reviews/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("reviewService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://review-service"))
                .route("shipping-service", r -> r
                        .path("/api/shipping/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("shippingService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://shipping-service"))
                .route("search-service", r -> r
                        .path("/api/search/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("searchService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://search-service"))
                .route("notification-service", r -> r
                        .path("/api/notifications/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("notificationService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://notification-service"))
                .route("recommendation-service", r -> r
                        .path("/api/recommendations/**")
                        .filters(f -> f
                                .circuitBreaker(cb -> cb
                                        .setName("recommendationService")
                                        .setFallbackUri("forward:/fallback"))
                                .setRequestSize(5000000L))
                        .uri("lb://recommendation-service"))
                .build();
    }
}

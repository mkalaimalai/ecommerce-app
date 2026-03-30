package com.ecommerce.recommendation.controller;

import com.ecommerce.recommendation.dto.RecommendationResponse;
import com.ecommerce.recommendation.dto.TrackPurchaseRequest;
import com.ecommerce.recommendation.dto.TrackViewRequest;
import com.ecommerce.recommendation.service.RecommendationService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "Product recommendations and tracking")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @Operation(summary = "Get user recommendations", description = "Retrieve personalized product recommendations for a user.")
    @ApiResponse(responseCode = "200", description = "Recommendations returned")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendations(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.getRecommendations(userId, limit));
    }

    @Operation(summary = "Get popular products", description = "Retrieve globally popular products.")
    @ApiResponse(responseCode = "200", description = "Popular products returned")
    @GetMapping("/popular")
    public ResponseEntity<List<RecommendationResponse>> getPopularProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.getPopularProducts(limit));
    }

    @Operation(summary = "Track a product view", description = "Record that a user viewed a product.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "View tracked"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping("/track/view")
    public ResponseEntity<Void> trackView(@Valid @RequestBody TrackViewRequest request) {
        recommendationService.trackView(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Track a purchase", description = "Record that a user purchased a product.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Purchase tracked"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping("/track/purchase")
    public ResponseEntity<Void> trackPurchase(@Valid @RequestBody TrackPurchaseRequest request) {
        recommendationService.trackPurchase(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}

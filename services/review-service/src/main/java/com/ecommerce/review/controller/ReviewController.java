package com.ecommerce.review.controller;

import com.ecommerce.review.dto.CreateReviewRequest;
import com.ecommerce.review.dto.ProductRatingResponse;
import com.ecommerce.review.dto.ReviewResponse;
import com.ecommerce.review.service.ReviewService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Product review and rating operations")
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "Create a review", description = "Submit a new product review.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Review created"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.createReview(request));
    }

    @Operation(summary = "Get a review by ID", description = "Retrieve a single review by its identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review found"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getReview(@PathVariable UUID id) {
        return ResponseEntity.ok(reviewService.getReviewById(id));
    }

    @Operation(summary = "Get reviews by product", description = "Retrieve paginated reviews for a product.")
    @ApiResponse(responseCode = "200", description = "Reviews retrieved")
    @GetMapping("/product/{productId}")
    public ResponseEntity<Page<ReviewResponse>> getReviewsByProduct(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(reviewService.getReviewsByProduct(productId, PageRequest.of(page, size)));
    }

    @Operation(summary = "Get reviews by user", description = "Retrieve paginated reviews written by a user.")
    @ApiResponse(responseCode = "200", description = "Reviews retrieved")
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<ReviewResponse>> getReviewsByUser(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(reviewService.getReviewsByUser(userId, PageRequest.of(page, size)));
    }

    @Operation(summary = "Get product rating", description = "Retrieve aggregate rating for a product.")
    @ApiResponse(responseCode = "200", description = "Rating retrieved")
    @GetMapping("/product/{productId}/rating")
    public ResponseEntity<ProductRatingResponse> getProductRating(@PathVariable UUID productId) {
        return ResponseEntity.ok(reviewService.getProductRating(productId));
    }

    @Operation(summary = "Mark review as helpful", description = "Increment the helpful count for a review.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review updated"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @PostMapping("/{id}/helpful")
    public ResponseEntity<ReviewResponse> markHelpful(@PathVariable UUID id) {
        return ResponseEntity.ok(reviewService.markHelpful(id));
    }

    @Operation(summary = "Delete a review", description = "Remove a review by its identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Review deleted"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id) {
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}

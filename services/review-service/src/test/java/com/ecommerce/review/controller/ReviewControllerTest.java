package com.ecommerce.review.controller;

import com.ecommerce.review.dto.*;
import com.ecommerce.review.exception.DuplicateReviewException;
import com.ecommerce.review.exception.GlobalExceptionHandler;
import com.ecommerce.review.service.ReviewService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
@Import(GlobalExceptionHandler.class)
class ReviewControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ReviewService reviewService;

    private final UUID reviewId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();
    private final ReviewResponse sampleResponse = new ReviewResponse(
            reviewId, productId, UUID.randomUUID(), 5, "Great!", "Love it",
            true, 0, LocalDateTime.now(), LocalDateTime.now());

    @Test
    @DisplayName("POST /api/reviews → 201")
    void createReview_returnsCreated() throws Exception {
        when(reviewService.createReview(any())).thenReturn(sampleResponse);

        var request = new CreateReviewRequest(productId, UUID.randomUUID(), 5, "Great!", "Love it");

        mockMvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));
    }

    @Test
    @DisplayName("POST /api/reviews → 409 on duplicate")
    void createReview_returnsConflict() throws Exception {
        when(reviewService.createReview(any())).thenThrow(new DuplicateReviewException(productId, UUID.randomUUID()));

        var request = new CreateReviewRequest(productId, UUID.randomUUID(), 5, "Great!", "Love it");

        mockMvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /api/reviews/product/{productId}/rating → 200")
    void getProductRating_returnsOk() throws Exception {
        var rating = new ProductRatingResponse(productId, 4.5, 10L);
        when(reviewService.getProductRating(productId)).thenReturn(rating);

        mockMvc.perform(get("/api/reviews/product/{productId}/rating", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageRating").value(4.5));
    }
}

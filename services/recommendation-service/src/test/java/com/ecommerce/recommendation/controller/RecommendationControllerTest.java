package com.ecommerce.recommendation.controller;

import com.ecommerce.recommendation.dto.RecommendationResponse;
import com.ecommerce.recommendation.dto.TrackViewRequest;
import com.ecommerce.recommendation.dto.TrackPurchaseRequest;
import com.ecommerce.recommendation.exception.GlobalExceptionHandler;
import com.ecommerce.recommendation.service.RecommendationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecommendationController.class)
@Import(GlobalExceptionHandler.class)
class RecommendationControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private RecommendationService recommendationService;

    @Test
    @DisplayName("GET /api/recommendations/{userId} → 200")
    void getRecommendations_returnsOk() throws Exception {
        UUID userId = UUID.randomUUID();
        var rec = new RecommendationResponse(UUID.randomUUID(), "Widget", "Electronics", 0.95);
        when(recommendationService.getRecommendations(eq(userId), eq(10))).thenReturn(List.of(rec));

        mockMvc.perform(get("/api/recommendations/user/{userId}", userId)
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productName").value("Widget"));
    }

    @Test
    @DisplayName("POST /api/recommendations/track/view → 200")
    void trackView_returnsOk() throws Exception {
        doNothing().when(recommendationService).trackView(any());

        var request = new TrackViewRequest(UUID.randomUUID(), UUID.randomUUID(), "Widget", "Electronics");

        mockMvc.perform(post("/api/recommendations/track/view")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /api/recommendations/popular → 200")
    void getPopular_returnsOk() throws Exception {
        var rec = new RecommendationResponse(UUID.randomUUID(), "Popular Widget", "Electronics", 100.0);
        when(recommendationService.getPopularProducts(10)).thenReturn(List.of(rec));

        mockMvc.perform(get("/api/recommendations/popular")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productName").value("Popular Widget"));
    }
}

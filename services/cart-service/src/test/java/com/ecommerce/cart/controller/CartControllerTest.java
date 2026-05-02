package com.ecommerce.cart.controller;

import com.ecommerce.cart.domain.CartStatus;
import com.ecommerce.cart.dto.*;
import com.ecommerce.cart.exception.CartNotFoundException;
import com.ecommerce.cart.exception.GlobalExceptionHandler;
import com.ecommerce.cart.service.CartService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@Import(GlobalExceptionHandler.class)
class CartControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private CartService cartService;

    private final UUID userId = UUID.randomUUID();
    private final CartResponse sampleResponse = new CartResponse(
            UUID.randomUUID(), userId, List.of(), BigDecimal.ZERO, CartStatus.ACTIVE);

    @Test
    @DisplayName("GET /api/cart/{userId} → 200")
    void getCart_returnsOk() throws Exception {
        when(cartService.getCart(userId)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/cart/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId.toString()));
    }

    @Test
    @DisplayName("GET /api/cart/{userId} → 404 when no active cart")
    void getCart_returnsNotFound() throws Exception {
        when(cartService.getCart(userId)).thenThrow(new CartNotFoundException("Not found"));

        mockMvc.perform(get("/api/cart/{userId}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/cart/{userId}/items → 200")
    void addItem_returnsOk() throws Exception {
        when(cartService.addItem(eq(userId), any())).thenReturn(sampleResponse);

        var request = new AddToCartRequest(UUID.randomUUID(), "Widget", 2, BigDecimal.TEN);

        mockMvc.perform(post("/api/cart/{userId}/items", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("DELETE /api/cart/{userId} → 204")
    void clearCart_returnsNoContent() throws Exception {
        doNothing().when(cartService).clearCart(userId);

        mockMvc.perform(delete("/api/cart/{userId}", userId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/cart/{userId}/checkout → 200")
    void checkout_returnsOk() throws Exception {
        var checkedOut = new CartResponse(UUID.randomUUID(), userId, List.of(), BigDecimal.ZERO, CartStatus.CHECKED_OUT);
        when(cartService.checkout(userId)).thenReturn(checkedOut);

        mockMvc.perform(post("/api/cart/{userId}/checkout", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CHECKED_OUT"));
    }
}

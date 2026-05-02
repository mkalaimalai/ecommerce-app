package com.ecommerce.order.controller;

import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.exception.GlobalExceptionHandler;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.exception.InvalidOrderStateException;
import com.ecommerce.order.service.OrderService;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private OrderService orderService;

    @Test
    @DisplayName("POST /api/orders → 201 with valid request")
    void createOrder_returnsCreated() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        var response = new OrderResponse(orderId, userId, "ORD-123", List.of(),
                BigDecimal.TEN, OrderStatus.PENDING, "123 Main St", null, null,
                LocalDateTime.now(), LocalDateTime.now());
        when(orderService.createOrder(any())).thenReturn(response);

        var request = new CreateOrderRequest(userId,
                List.of(new OrderItemRequest(UUID.randomUUID(), "Widget", 1, BigDecimal.TEN)),
                "123 Main St", null);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").value("ORD-123"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("GET /api/orders/{id} → 200 when found")
    void getOrderById_returnsOk() throws Exception {
        UUID orderId = UUID.randomUUID();
        var response = new OrderResponse(orderId, UUID.randomUUID(), "ORD-123", List.of(),
                BigDecimal.TEN, OrderStatus.PENDING, "123 Main St", null, null,
                LocalDateTime.now(), LocalDateTime.now());
        when(orderService.getOrderById(orderId)).thenReturn(response);

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId.toString()));
    }

    @Test
    @DisplayName("GET /api/orders/{id} → 404 when not found")
    void getOrderById_returnsNotFound() throws Exception {
        UUID orderId = UUID.randomUUID();
        when(orderService.getOrderById(orderId)).thenThrow(new OrderNotFoundException("Not found"));

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/orders/{id}/cancel → 200 when valid")
    void cancelOrder_returnsOk() throws Exception {
        UUID orderId = UUID.randomUUID();
        var response = new OrderResponse(orderId, UUID.randomUUID(), "ORD-123", List.of(),
                BigDecimal.TEN, OrderStatus.CANCELLED, "123 Main St", null, null,
                LocalDateTime.now(), LocalDateTime.now());
        when(orderService.cancelOrder(orderId)).thenReturn(response);

        mockMvc.perform(post("/api/orders/{id}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @DisplayName("PUT /api/orders/{id}/status → 200 with valid status")
    void updateOrderStatus_returnsOk() throws Exception {
        UUID orderId = UUID.randomUUID();
        var response = new OrderResponse(orderId, UUID.randomUUID(), "ORD-123", List.of(),
                BigDecimal.TEN, OrderStatus.CONFIRMED, "123 Main St", null, null,
                LocalDateTime.now(), LocalDateTime.now());
        when(orderService.updateOrderStatus(any(), any())).thenReturn(response);

        mockMvc.perform(put("/api/orders/{id}/status", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateOrderStatusRequest(OrderStatus.CONFIRMED))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}

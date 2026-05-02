package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.domain.MovementType;
import com.ecommerce.inventory.dto.*;
import com.ecommerce.inventory.exception.GlobalExceptionHandler;
import com.ecommerce.inventory.exception.InsufficientStockException;
import com.ecommerce.inventory.service.InventoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
@Import(GlobalExceptionHandler.class)
class InventoryControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private InventoryService inventoryService;

    private final UUID productId = UUID.randomUUID();
    private final InventoryResponse sampleResponse = new InventoryResponse(
            UUID.randomUUID(), productId, "SKU-001", 100, 0, 10, 50, "A1",
            Instant.now(), Instant.now(), Instant.now());

    @Test
    @DisplayName("GET /api/inventory/{productId} → 200")
    void getInventory_returnsOk() throws Exception {
        when(inventoryService.getInventory(productId)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/inventory/{productId}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantityAvailable").value(100));
    }

    @Test
    @DisplayName("GET /api/inventory/{productId}/availability → 200")
    void checkAvailability_returnsOk() throws Exception {
        var availability = new StockAvailabilityResponse(productId, true, 100);
        when(inventoryService.checkAvailability(productId, 10)).thenReturn(availability);

        mockMvc.perform(get("/api/inventory/{productId}/availability", productId)
                        .param("quantity", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("POST /api/inventory/reserve → 200")
    void reserveStock_returnsOk() throws Exception {
        when(inventoryService.reserveStock(any())).thenReturn(sampleResponse);

        var request = new ReserveStockRequest(productId, 5, "order-123");

        mockMvc.perform(post("/api/inventory/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /api/inventory/reserve → 409 on insufficient stock")
    void reserveStock_returnsBadRequest() throws Exception {
        when(inventoryService.reserveStock(any())).thenThrow(new InsufficientStockException("Insufficient"));

        var request = new ReserveStockRequest(productId, 999, "order-123");

        mockMvc.perform(post("/api/inventory/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /api/inventory/low-stock → 200")
    void getLowStock_returnsOk() throws Exception {
        when(inventoryService.getItemsBelowReorderLevel()).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/inventory/low-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("SKU-001"));
    }
}

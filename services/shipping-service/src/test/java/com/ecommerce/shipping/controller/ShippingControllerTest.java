package com.ecommerce.shipping.controller;

import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.domain.ShippingMethod;
import com.ecommerce.shipping.dto.*;
import com.ecommerce.shipping.exception.GlobalExceptionHandler;
import com.ecommerce.shipping.exception.ShipmentNotFoundException;
import com.ecommerce.shipping.service.ShippingService;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShippingController.class)
@Import(GlobalExceptionHandler.class)
class ShippingControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ShippingService shippingService;

    private final UUID shipmentId = UUID.randomUUID();
    private final ShipmentResponse sampleResponse = new ShipmentResponse(
            shipmentId, UUID.randomUUID(), "SHIP-123", "FedEx", ShippingMethod.STANDARD,
            ShipmentStatus.PENDING, "Origin", "Destination",
            LocalDate.now().plusDays(7), null, new BigDecimal("9.99"),
            LocalDateTime.now(), LocalDateTime.now());

    @Test
    @DisplayName("POST /api/shipping → 201")
    void createShipment_returnsCreated() throws Exception {
        when(shippingService.createShipment(any())).thenReturn(sampleResponse);

        var request = new CreateShipmentRequest(UUID.randomUUID(), "FedEx", ShippingMethod.STANDARD,
                "Origin", "Destination", new BigDecimal("9.99"));

        mockMvc.perform(post("/api/shipping")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.trackingNumber").value("SHIP-123"));
    }

    @Test
    @DisplayName("GET /api/shipping/{id} → 200")
    void getShipment_returnsOk() throws Exception {
        when(shippingService.getShipmentById(shipmentId)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/shipping/{id}", shipmentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carrier").value("FedEx"));
    }

    @Test
    @DisplayName("GET /api/shipping/{id} → 404")
    void getShipment_returnsNotFound() throws Exception {
        when(shippingService.getShipmentById(shipmentId)).thenThrow(new ShipmentNotFoundException("Not found"));

        mockMvc.perform(get("/api/shipping/{id}", shipmentId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/shipping/{id}/status → 200")
    void updateStatus_returnsOk() throws Exception {
        var delivered = new ShipmentResponse(shipmentId, UUID.randomUUID(), "SHIP-123", "FedEx",
                ShippingMethod.STANDARD, ShipmentStatus.DELIVERED, "Origin", "Destination",
                LocalDate.now().plusDays(7), LocalDate.now(), new BigDecimal("9.99"),
                LocalDateTime.now(), LocalDateTime.now());
        when(shippingService.updateShipmentStatus(any(), any())).thenReturn(delivered);

        mockMvc.perform(put("/api/shipping/{id}/status", shipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateShipmentStatusRequest(ShipmentStatus.DELIVERED, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));
    }
}

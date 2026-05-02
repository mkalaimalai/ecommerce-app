package com.ecommerce.payment.controller;

import com.ecommerce.payment.domain.PaymentMethod;
import com.ecommerce.payment.domain.PaymentStatus;
import com.ecommerce.payment.dto.*;
import com.ecommerce.payment.exception.GlobalExceptionHandler;
import com.ecommerce.payment.exception.PaymentNotFoundException;
import com.ecommerce.payment.service.PaymentService;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
@Import(GlobalExceptionHandler.class)
class PaymentControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private PaymentService paymentService;

    private final UUID paymentId = UUID.randomUUID();
    private final PaymentResponse sampleResponse = new PaymentResponse(
            paymentId, UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("99.99"),
            "USD", PaymentMethod.CREDIT_CARD, PaymentStatus.COMPLETED, "TXN-123",
            null, LocalDateTime.now(), LocalDateTime.now());

    @Test
    @DisplayName("POST /api/payments/process → 201")
    void processPayment_returnsCreated() throws Exception {
        when(paymentService.processPayment(any())).thenReturn(sampleResponse);

        var request = new ProcessPaymentRequest(UUID.randomUUID(), UUID.randomUUID(),
                new BigDecimal("99.99"), "USD", PaymentMethod.CREDIT_CARD);

        mockMvc.perform(post("/api/payments/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("GET /api/payments/{id} → 200")
    void getPaymentById_returnsOk() throws Exception {
        when(paymentService.getPaymentById(paymentId)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/payments/{id}", paymentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("TXN-123"));
    }

    @Test
    @DisplayName("GET /api/payments/{id} → 404")
    void getPaymentById_returnsNotFound() throws Exception {
        when(paymentService.getPaymentById(paymentId)).thenThrow(new PaymentNotFoundException("Not found"));

        mockMvc.perform(get("/api/payments/{id}", paymentId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/payments/{id}/refund → 200")
    void refundPayment_returnsOk() throws Exception {
        var refunded = new PaymentResponse(paymentId, UUID.randomUUID(), UUID.randomUUID(),
                new BigDecimal("99.99"), "USD", PaymentMethod.CREDIT_CARD,
                PaymentStatus.REFUNDED, "TXN-123", "Customer requested",
                LocalDateTime.now(), LocalDateTime.now());
        when(paymentService.refundPayment(any(), any())).thenReturn(refunded);

        mockMvc.perform(post("/api/payments/{id}/refund", paymentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefundRequest("Customer requested"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REFUNDED"));
    }
}

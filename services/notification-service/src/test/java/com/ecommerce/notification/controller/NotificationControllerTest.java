package com.ecommerce.notification.controller;

import com.ecommerce.notification.domain.NotificationChannel;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.domain.NotificationType;
import com.ecommerce.notification.dto.NotificationResponse;
import com.ecommerce.notification.dto.SendNotificationRequest;
import com.ecommerce.notification.exception.GlobalExceptionHandler;
import com.ecommerce.notification.service.NotificationService;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@Import(GlobalExceptionHandler.class)
class NotificationControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private NotificationService notificationService;

    private final UUID notificationId = UUID.randomUUID();
    private final NotificationResponse sampleResponse = new NotificationResponse(
            notificationId, UUID.randomUUID(), NotificationType.ORDER_CONFIRMATION,
            NotificationChannel.EMAIL, "user@example.com", "Order Confirmed",
            "Your order is confirmed", NotificationStatus.SENT, Instant.now(), null, Instant.now());

    @Test
    @DisplayName("POST /api/notifications → 201")
    void sendNotification_returnsCreated() throws Exception {
        when(notificationService.sendNotification(any())).thenReturn(sampleResponse);

        var request = new SendNotificationRequest(UUID.randomUUID(), NotificationType.ORDER_CONFIRMATION,
                NotificationChannel.EMAIL, "user@example.com", "Order Confirmed", "Your order is confirmed");

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    @DisplayName("GET /api/notifications/{id} → 200")
    void getNotification_returnsOk() throws Exception {
        when(notificationService.getNotificationById(notificationId)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/notifications/{id}", notificationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recipient").value("user@example.com"));
    }
}

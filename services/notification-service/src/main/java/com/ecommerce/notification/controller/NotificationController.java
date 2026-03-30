package com.ecommerce.notification.controller;

import com.ecommerce.notification.dto.NotificationResponse;
import com.ecommerce.notification.dto.SendNotificationRequest;
import com.ecommerce.notification.service.NotificationService;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Notification management")
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "Send a notification", description = "Send a new notification to a user.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Notification sent"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(@Valid @RequestBody SendNotificationRequest request) {
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get a notification by ID", description = "Retrieve a single notification by its identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notification found"),
            @ApiResponse(responseCode = "404", description = "Notification not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotification(@PathVariable UUID id) {
        return ResponseEntity.ok(notificationService.getNotificationById(id));
    }

    @Operation(summary = "Get notifications by user", description = "Retrieve paginated notifications for a user.")
    @ApiResponse(responseCode = "200", description = "Notifications retrieved")
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<NotificationResponse>> getNotificationsByUser(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(notificationService.getNotificationsByUser(userId, PageRequest.of(page, size)));
    }

    @Operation(summary = "Retry failed notifications", description = "Re-attempt delivery of all failed notifications.")
    @ApiResponse(responseCode = "200", description = "Retry results returned")
    @PostMapping("/retry-failed")
    public ResponseEntity<List<NotificationResponse>> retryFailedNotifications() {
        return ResponseEntity.ok(notificationService.retryFailedNotifications());
    }
}

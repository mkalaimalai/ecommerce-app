package com.ecommerce.shipping.controller;

import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.dto.CreateShipmentRequest;
import com.ecommerce.shipping.dto.ShipmentResponse;
import com.ecommerce.shipping.dto.UpdateShipmentStatusRequest;
import com.ecommerce.shipping.service.ShippingService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping", description = "Shipment tracking and management")
public class ShippingController {

    private final ShippingService shippingService;

    @Operation(summary = "Create a shipment", description = "Creates a new shipment for an order.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Shipment created"),
            @ApiResponse(responseCode = "400", description = "Invalid shipment request")
    })
    @PostMapping
    public ResponseEntity<ShipmentResponse> createShipment(@Valid @RequestBody CreateShipmentRequest request) {
        ShipmentResponse response = shippingService.createShipment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get shipment by ID", description = "Retrieves shipment details by shipment ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Shipment found"),
            @ApiResponse(responseCode = "404", description = "Shipment not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ShipmentResponse> getShipmentById(@PathVariable UUID id) {
        return ResponseEntity.ok(shippingService.getShipmentById(id));
    }

    @Operation(summary = "Get shipment by order ID", description = "Retrieves shipment details for a specific order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Shipment found"),
            @ApiResponse(responseCode = "404", description = "Shipment not found for order")
    })
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ShipmentResponse> getShipmentByOrderId(@PathVariable UUID orderId) {
        return ResponseEntity.ok(shippingService.getShipmentByOrderId(orderId));
    }

    @Operation(summary = "Get shipment by tracking number", description = "Retrieves shipment details using the tracking number.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Shipment found"),
            @ApiResponse(responseCode = "404", description = "Tracking number not found")
    })
    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ShipmentResponse> getShipmentByTrackingNumber(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(shippingService.getShipmentByTrackingNumber(trackingNumber));
    }

    @Operation(summary = "Update shipment status", description = "Updates the status of a shipment.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "404", description = "Shipment not found")
    })
    @PutMapping("/{id}/status")
    public ResponseEntity<ShipmentResponse> updateShipmentStatus(
            @PathVariable UUID id, @Valid @RequestBody UpdateShipmentStatusRequest request) {
        return ResponseEntity.ok(shippingService.updateShipmentStatus(id, request));
    }

    @Operation(summary = "Get shipments by status", description = "Retrieves paginated shipments filtered by status.")
    @ApiResponse(responseCode = "200", description = "Shipments retrieved")
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<ShipmentResponse>> getShipmentsByStatus(
            @PathVariable ShipmentStatus status, Pageable pageable) {
        return ResponseEntity.ok(shippingService.getShipmentsByStatus(status, pageable));
    }
}

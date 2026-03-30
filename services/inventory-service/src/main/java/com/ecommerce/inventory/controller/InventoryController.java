package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.*;
import com.ecommerce.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Stock and inventory management")
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "Get inventory", description = "Retrieves inventory details for a product.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inventory found"),
            @ApiResponse(responseCode = "404", description = "Product inventory not found")
    })
    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable UUID productId) {
        return ResponseEntity.ok(inventoryService.getInventory(productId));
    }

    @Operation(summary = "Check stock availability", description = "Checks if the requested quantity is available.")
    @ApiResponse(responseCode = "200", description = "Availability status returned")
    @GetMapping("/{productId}/availability")
    public ResponseEntity<StockAvailabilityResponse> checkAvailability(
            @PathVariable UUID productId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(inventoryService.checkAvailability(productId, quantity));
    }

    @Operation(summary = "Reserve stock", description = "Reserves inventory for an order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock reserved"),
            @ApiResponse(responseCode = "400", description = "Insufficient stock")
    })
    @PostMapping("/reserve")
    public ResponseEntity<InventoryResponse> reserveStock(@Valid @RequestBody ReserveStockRequest request) {
        return ResponseEntity.ok(inventoryService.reserveStock(request));
    }

    @Operation(summary = "Release reserved stock", description = "Releases previously reserved inventory.")
    @ApiResponse(responseCode = "200", description = "Stock released")
    @PostMapping("/release")
    public ResponseEntity<InventoryResponse> releaseStock(@Valid @RequestBody ReserveStockRequest request) {
        return ResponseEntity.ok(inventoryService.releaseStock(
                request.productId(), request.quantity(), request.orderId()));
    }

    @Operation(summary = "Update stock level", description = "Updates the stock quantity for a product.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock updated"),
            @ApiResponse(responseCode = "400", description = "Invalid stock update request")
    })
    @PutMapping("/update")
    public ResponseEntity<InventoryResponse> updateStock(@Valid @RequestBody StockUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.updateStock(request));
    }

    @Operation(summary = "Get low stock items", description = "Lists items below their reorder level.")
    @ApiResponse(responseCode = "200", description = "Low stock items retrieved")
    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponse>> getLowStockItems() {
        return ResponseEntity.ok(inventoryService.getItemsBelowReorderLevel());
    }
}

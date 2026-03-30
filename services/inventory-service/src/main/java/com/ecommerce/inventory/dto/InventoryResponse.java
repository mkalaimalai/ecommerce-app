package com.ecommerce.inventory.dto;

import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(
        UUID id,
        UUID productId,
        String sku,
        int quantityAvailable,
        int quantityReserved,
        int reorderLevel,
        int reorderQuantity,
        String warehouseLocation,
        Instant lastRestockedAt,
        Instant createdAt,
        Instant updatedAt
) {
}

package com.ecommerce.cart.dto;

import jakarta.validation.constraints.Positive;

public record UpdateCartItemRequest(
        @Positive(message = "Quantity must be positive")
        int quantity
) {
}

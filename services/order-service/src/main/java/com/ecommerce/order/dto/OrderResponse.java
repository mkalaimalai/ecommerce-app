package com.ecommerce.order.dto;

import com.ecommerce.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID userId,
        String orderNumber,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        OrderStatus status,
        String shippingAddress,
        UUID paymentId,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

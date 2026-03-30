package com.ecommerce.payment.dto;

import com.ecommerce.payment.domain.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record ProcessPaymentRequest(
        @NotNull UUID orderId,
        @NotNull UUID userId,
        @NotNull @Positive BigDecimal amount,
        String currency,
        @NotNull PaymentMethod paymentMethod
) {}

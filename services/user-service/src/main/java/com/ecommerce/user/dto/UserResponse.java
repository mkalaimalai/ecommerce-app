package com.ecommerce.user.dto;

import com.ecommerce.user.domain.UserRole;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        String phone,
        UserRole role,
        boolean active,
        Instant createdAt
) {}

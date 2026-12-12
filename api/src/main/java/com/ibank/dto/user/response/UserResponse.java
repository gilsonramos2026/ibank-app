package com.ibank.dto.user.response;

import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String avatarUrl,
        String language,
        String role,
        Instant createdAt
) {}

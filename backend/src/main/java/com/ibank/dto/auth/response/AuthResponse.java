package com.ibank.dto.auth.response;

import com.ibank.dto.user.response.UserResponse;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {
}
package com.ibank.mapper;

import com.ibank.domain.entity.User;
import com.ibank.dto.auth.request.RegisterRequest;
import com.ibank.dto.auth.response.AuthResponse;
import com.ibank.dto.auth.response.OtpDispatchResponse;
import com.ibank.dto.user.response.UserResponse;
import java.time.Instant;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public User toUser(RegisterRequest request, String encodedPassword) {
        return User.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase(Locale.ROOT))
                .phone(request.phone() != null ? request.phone().trim() : null)
                .passwordHash(encodedPassword)
                .build();
    }

    public AuthResponse toAuthResponse(
            String accessToken,
            String refreshToken,
            long expiresIn,
            UserResponse user
    ) {
        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                expiresIn,
                user
        );
    }

    public OtpDispatchResponse toOtpDispatchResponse(
            String message,
            String devOtp,
            Instant expiresAt
    ) {
        return new OtpDispatchResponse(
                message,
                devOtp,
                expiresAt
        );
    }
}
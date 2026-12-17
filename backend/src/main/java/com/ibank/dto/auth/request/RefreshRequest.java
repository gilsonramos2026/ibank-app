package com.ibank.dto.auth.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(

        @NotBlank(message = "Refresh token e obrigatorio")
        String refreshToken
) {
}
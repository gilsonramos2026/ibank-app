package com.ibank.dto.auth.response;

import java.time.Instant;

/** devOtp so e preenchido quando app.otp.expose-in-response=true (somente desenvolvimento). */
public record OtpDispatchResponse(
        String message,
        String devOtp,
        Instant expiresAt
) {
}

package com.ibank.service;

import com.ibank.dto.auth.request.*;
import com.ibank.dto.auth.response.AuthResponse;
import com.ibank.dto.auth.response.OtpDispatchResponse;
import com.ibank.dto.common.response.MessageResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshRequest request);

    /** Emite uma nova sessão (tokens) para o usuário autenticado via biometria. */
    AuthResponse issueSession(Long userId);

    OtpDispatchResponse forgotPassword(ForgotPasswordRequest request);

    MessageResponse verifyOtp(VerifyOtpRequest request);

    MessageResponse resetPassword(ResetPasswordRequest request);
}
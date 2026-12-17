package com.ibank.controller;

import com.ibank.dto.auth.request.ForgotPasswordRequest;
import com.ibank.dto.auth.request.LoginRequest;
import com.ibank.dto.auth.request.RefreshRequest;
import com.ibank.dto.auth.request.RegisterRequest;
import com.ibank.dto.auth.request.ResetPasswordRequest;
import com.ibank.dto.auth.request.VerifyOtpRequest;
import com.ibank.dto.auth.response.AuthResponse;
import com.ibank.dto.auth.response.OtpDispatchResponse;
import com.ibank.dto.common.response.MessageResponse;
import com.ibank.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Cadastro, login, refresh de token e recuperacao de senha")
@SecurityRequirements // endpoints publicos: sem cadeado no Swagger
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria usuario, conta corrente, cartao de debito e bonus de boas-vindas")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica e devolve access/refresh token JWT")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Troca um refresh token por um novo par de tokens")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Envia um OTP de 6 digitos para redefinir a senha")
    public OtpDispatchResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Valida o OTP sem consumi-lo (passo intermediario da UI)")
    public MessageResponse verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return authService.verifyOtp(request);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Define a nova senha usando o OTP")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
}
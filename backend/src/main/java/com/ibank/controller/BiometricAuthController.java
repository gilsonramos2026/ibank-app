package com.ibank.controller;

import com.ibank.dto.auth.response.AuthResponse;
import com.ibank.dto.biometric.request.AssertionPayloadRequest;
import com.ibank.dto.biometric.request.LoginOptionsRequest;
import com.ibank.dto.biometric.response.AssertionOptionsResponse;
import com.ibank.service.BiometricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Login com impressão digital (WebAuthn / Passkeys). Rota pública em /api/v1/auth/biometric/**. */
@RestController
@RequestMapping("/api/v1/auth/biometric")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Cadastro, login, biometria e recuperação de senha")
public class BiometricAuthController {

    private final BiometricService biometricService;

    @PostMapping("/options")
    @Operation(summary = "Passo 1 do login biométrico: gera o desafio para navigator.credentials.get()")
    public AssertionOptionsResponse options(@Valid @RequestBody LoginOptionsRequest request) {
        return biometricService.loginOptions(request.email());
    }

    @PostMapping("/login")
    @Operation(summary = "Passo 2 do login biométrico: valida a assinatura e devolve os tokens JWT")
    public AuthResponse login(@Valid @RequestBody AssertionPayloadRequest request) {
        return biometricService.login(request);
    }
}

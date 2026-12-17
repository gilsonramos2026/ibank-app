package com.ibank.controller;

import com.ibank.dto.biometric.request.AssertionPayloadRequest;
import com.ibank.dto.biometric.request.RegisterBiometricRequest;
import com.ibank.dto.biometric.response.AssertionOptionsResponse;
import com.ibank.dto.biometric.response.BiometricCredentialResponse;
import com.ibank.dto.biometric.response.RegistrationOptionsResponse;
import com.ibank.dto.transfer.response.TransferResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.BiometricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/biometrics")
@RequiredArgsConstructor
@Tag(name = "Biometrics", description = "Impressão digital (WebAuthn): cadastro, gerenciamento e confirmação de transferência")
public class BiometricController {

    private final BiometricService biometricService;

    @GetMapping
    @Operation(summary = "Lista as digitais/dispositivos cadastrados")
    public List<BiometricCredentialResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return biometricService.list(user.id());
    }

    @PostMapping("/registration/options")
    @Operation(summary = "Passo 1 do cadastro: gera o desafio para navigator.credentials.create()")
    public RegistrationOptionsResponse registrationOptions(@AuthenticationPrincipal AuthenticatedUser user) {
        return biometricService.registrationOptions(user.id());
    }

    @PostMapping("/registration")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Passo 2 do cadastro: valida a resposta do autenticador e salva a chave pública")
    public BiometricCredentialResponse register(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody RegisterBiometricRequest request
    ) {
        return biometricService.register(user.id(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove uma digital/dispositivo")
    public void remove(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        biometricService.remove(user.id(), id);
    }

    @PostMapping("/transfers/{transferId}/options")
    @Operation(summary = "Passo 1 da confirmação por digital: gera o desafio vinculado à transferência")
    public AssertionOptionsResponse transferOptions(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long transferId
    ) {
        return biometricService.transferOptions(user.id(), transferId);
    }

    @PostMapping("/transfers/{transferId}/confirm")
    @Operation(summary = "Passo 2: valida a assinatura e conclui a transferência (sem OTP)")
    public TransferResponse confirmTransfer(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long transferId,
            @Valid @RequestBody AssertionPayloadRequest request
    ) {
        return biometricService.confirmTransfer(user.id(), transferId, request);
    }
}
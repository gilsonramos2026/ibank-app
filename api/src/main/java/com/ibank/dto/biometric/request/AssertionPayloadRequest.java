package com.ibank.dto.biometric.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssertionPayloadRequest(
        @NotBlank(message = "Credencial biométrica não informada.")
        @Size(max = 1400, message = "Credencial biométrica inválida.")
        String credentialId,

        @NotBlank(message = "Dados de validação da biometria ausentes ou inválidos.")
        @Size(max = 4096, message = "Dados de validação excedem o limite permitido.")
        String clientDataJSON,

        @NotBlank(message = "Dados de verificação do autenticador ausentes ou inválidos.")
        @Size(max = 2048, message = "Dados de verificação excedem o limite permitido.")
        String authenticatorData,

        @NotBlank(message = "Assinatura biométrica ausente ou inválida.")
        @Size(max = 2048, message = "Assinatura biométrica excede o limite permitido.")
        String signature
) {}

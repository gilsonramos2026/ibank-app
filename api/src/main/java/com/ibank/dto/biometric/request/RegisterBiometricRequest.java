package com.ibank.dto.biometric.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterBiometricRequest(
        @NotBlank(message = "Dados de autenticação biométrica inválidos ou ausentes.")
        @Size(max = 4096, message = "Dados de autenticação biométrica excedem o limite permitido.")
        String clientDataJSON,

        @NotBlank(message = "Dados do dispositivo biométrico inválidos ou ausentes.")
        @Size(max = 16384, message = "Dados do dispositivo biométrico excedem o limite permitido.")
        String attestationObject,

        @Size(max = 60, message = "O nome do dispositivo deve ter no máximo 60 caracteres.")
        String deviceName
) {}

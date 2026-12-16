package com.ibank.dto.biometric.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginOptionsRequest(
        @NotBlank(message = "Informe o seu e-mail.")
        @Email(message = "Informe um e-mail válido.")
        String email
) {}
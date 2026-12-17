package com.ibank.dto.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(

        @NotBlank(message = "E-mail e obrigatorio")
        @Email(message = "Formato de e-mail invalido")
        String email
) {
}

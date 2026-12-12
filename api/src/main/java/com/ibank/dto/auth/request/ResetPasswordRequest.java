package com.ibank.dto.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

        @NotBlank(message = "E-mail e obrigatorio")
        @Email(message = "Formato de e-mail invalido")
        String email,

        @NotBlank(message = "Codigo OTP e obrigatorio")
        @Size(min = 6, max = 6, message = "O codigo OTP deve ter exatamente 6 digitos")
        String otp,

        @NotBlank(message = "Nova senha e obrigatoria")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "A senha deve ter entre 8 e 72 caracteres, contendo letras e numeros"
        )
        String newPassword
) {
}
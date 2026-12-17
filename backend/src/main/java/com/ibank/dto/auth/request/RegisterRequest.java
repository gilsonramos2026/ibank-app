package com.ibank.dto.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Nome completo e obrigatorio")
        @Size(max = 100, message = "Nome completo deve ter no maximo 100 caracteres")
        String fullName,

        @NotBlank(message = "E-mail e obrigatorio")
        @Email(message = "Formato de e-mail invalido")
        String email,

        @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Numero de telefone invalido")
        String phone,

        @NotBlank(message = "Senha e obrigatoria")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "A senha deve ter entre 8 e 72 caracteres, contendo letras e numeros"
        )
        String password
) {
}
package com.ibank.dto.beneficiary.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BeneficiaryRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter, no máximo, 100 caracteres.")
        String name,

        @NotBlank(message = "O número da conta é obrigatório.")
        @Pattern(regexp = "^[0-9]{6,20}$", message = "O número da conta deve ter de 6 a 20 dígitos.")
        String accountNumber,

        @Size(max = 100, message = "O nome do banco deve ter, no máximo, 100 caracteres.")
        String bankName,

        @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Número de telefone inválido")
        String phone,

        boolean favorite
){}

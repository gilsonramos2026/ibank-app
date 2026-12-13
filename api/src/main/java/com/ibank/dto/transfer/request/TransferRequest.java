package com.ibank.dto.transfer.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(

        @NotNull(message = "A conta de origem é obrigatória.")
        Long fromAccountId,

        @NotBlank(message = "O número da conta de destino é obrigatório.")
        @Pattern(regexp = "^[0-9]{6,20}$", message = "O número da conta deve ter de 6 a 20 dígitos.")
        String toAccountNumber,

        @Size(max = 100, message = "O nome do banco deve ter no máximo 100 caracteres.")
        String bankName,

        @Size(max = 100, message = "O nome do destinatário deve ter no máximo 100 caracteres.")
        String recipientName,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser de, pelo menos, 0,01")
        BigDecimal amount,

        @Size(max = 140, message = "A nota deve ter no máximo 140 caracteres.")
        String note,

        boolean saveBeneficiary
) {
}

package com.ibank.dto.transfer.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmTransferRequest(
        @NotBlank(message = "O código OTP é obrigatório.")
        @Size(min = 6, max = 6, message = "O código OTP deve ter 6 caracteres.")
        String otp
) {
}

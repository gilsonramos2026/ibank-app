package com.ibank.dto.bill.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PayBillRequest(
        @NotNull(message = "O ID da fatura é obrigatório")
        @Positive(message = "O ID da fatura deve ser maior que zero")
        Long invoiceId,

        @NotNull(message = "O ID da conta é obrigatório")
        @Positive(message = "O ID da conta deve ser maior que zero")
        Long accountId
) {}
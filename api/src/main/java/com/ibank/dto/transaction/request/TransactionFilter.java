package com.ibank.dto.transaction.request;

import com.ibank.domain.enums.Direction;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record TransactionFilter(
        @Positive(message = "O ID da conta deve ser maior que zero")
        Long accountId,

        TransactionType type,

        Direction direction,

        TransactionCategory category,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate from,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate to,

        @Size(max = 120, message = "O termo de busca deve ter no maximo 120 caracteres")
        String q
) {
    @AssertTrue(message = "A data inicial nao pode ser maior que a data final")
    public boolean isValidDateRange() {
        if (from == null || to == null) {
            return true;
        }
        return !from.isAfter(to);
    }
}
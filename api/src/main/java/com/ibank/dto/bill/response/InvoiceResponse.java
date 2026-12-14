package com.ibank.dto.bill.response;

import com.ibank.domain.enums.BillType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceResponse(
        Long id,
        BillType type,
        String customerCode,
        String customerName,
        String address,
        String provider,
        String period,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        String currency,
        LocalDate dueDate,
        boolean paid
) {}
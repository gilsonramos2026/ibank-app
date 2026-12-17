package com.ibank.mapper;

import com.ibank.domain.entity.BillInvoice;
import com.ibank.dto.bill.response.InvoiceResponse;
import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class BillMapper {

    public InvoiceResponse toInvoiceResponse(BillInvoice invoice) {
        Objects.requireNonNull(invoice, "A fatura não pode ser nula");

        BigDecimal amount = requireNonNegative(invoice.getAmount(), "O valor da fatura não pode ser negativo");
        BigDecimal fee = invoice.getFee() != null
                ? requireNonNegative(invoice.getFee(), "A taxa não pode ser negativa")
                : BigDecimal.ZERO;

        BigDecimal total = amount.add(fee);

        return new InvoiceResponse(
                invoice.getId(),
                invoice.getType(),
                invoice.getCustomerCode(),
                invoice.getCustomerName(),
                invoice.getAddress(),
                invoice.getProvider(),
                invoice.getPeriod(),
                amount,
                fee,
                total,
                invoice.getCurrency(),
                invoice.getDueDate(),
                invoice.isPaid()
        );
    }

    private BigDecimal requireNonNegative(BigDecimal value, String message) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
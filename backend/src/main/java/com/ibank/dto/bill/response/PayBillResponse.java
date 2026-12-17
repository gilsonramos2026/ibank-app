package com.ibank.dto.bill.response;

import java.time.Instant;

public record PayBillResponse(
        String reference,
        InvoiceResponse invoice,
        Long accountId,
        Instant paidAt
) {}

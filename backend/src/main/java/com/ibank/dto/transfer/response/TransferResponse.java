package com.ibank.dto.transfer.response;

import com.ibank.domain.enums.TransferStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        Long id,
        String reference,
        TransferStatus status,
        Long fromAccountId,
        String fromAccountNumber,
        String toAccountNumber,
        String recipientName,
        String bankName,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        String currency,
        String note,
        boolean externalBank,
        Instant createdAt,
        Instant expiresAt,
        String transactionReference,
        String devOtp
) {}

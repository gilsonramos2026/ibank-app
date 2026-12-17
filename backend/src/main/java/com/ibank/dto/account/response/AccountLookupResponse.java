package com.ibank.dto.account.response;

public record AccountLookupResponse(
        String accountNumber,
        String ownerName,
        String currency,
        String bankName
) {
}

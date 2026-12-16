package com.ibank.mapper;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.Deposit;
import com.ibank.domain.entity.User;
import com.ibank.dto.deposit.request.DepositRequest;
import com.ibank.dto.deposit.response.DepositResponse;
import java.math.BigDecimal;
import java.util.List;

public final class DepositMapper {

    private DepositMapper() {}

    public static Deposit toEntity(
            DepositRequest request,
            User owner,
            Account account,
            String currency,
            String reference,
            BigDecimal balanceAfter
    ) {
        String normalizedNote = (request.note() == null || request.note().isBlank())
                ? null
                : request.note().trim();

        return Deposit.builder()
                .owner(owner)
                .account(account)
                .amount(request.amount())
                .currency(currency)
                .method(request.method())
                .reference(reference)
                .balanceAfter(balanceAfter)
                .note(normalizedNote)
                .build();
    }

    public static DepositResponse toResponse(Deposit entity) {
        if (entity == null) {
            return null;
        }
        Account account = entity.getAccount();
        Long accountId = account != null ? account.getId() : null;
        String accountNumber = account != null ? account.getAccountNumber() : null;

        return new DepositResponse(
                entity.getId(),
                entity.getReference(),
                accountId,
                accountNumber,
                entity.getAmount(),
                entity.getCurrency(),
                entity.getMethod(),
                entity.getBalanceAfter(),
                entity.getNote(),
                entity.getCreatedAt()
        );
    }

    public static List<DepositResponse> toResponseList(List<Deposit> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(DepositMapper::toResponse)
                .toList();
    }
}
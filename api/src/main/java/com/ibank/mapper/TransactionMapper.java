package com.ibank.mapper;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.dto.transaction.response.TransactionResponse;
import org.springframework.stereotype.Component;

@Component
public final class TransactionMapper {

    private TransactionMapper() {
    }

    public static TransactionResponse toResponse(BankTransaction tx) {
        Account account = tx.getAccount();
        return new TransactionResponse(
                tx.getId(),
                tx.getReference(),
                account.getId(),
                account.getAccountNumber(),
                tx.getType(),
                tx.getDirection(),
                tx.getCategory(),
                tx.getAmount(),
                tx.getFee(),
                account.getCurrency(),
                tx.getBalanceAfter(),
                tx.getDescription(),
                tx.getCounterpartName(),
                tx.getCounterpartAccount(),
                tx.getStatus(),
                tx.getCreatedAt()
        );
    }
}
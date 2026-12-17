package com.ibank.service.impl;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.enums.Direction;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionStatus;
import com.ibank.domain.enums.TransactionType;
import com.ibank.exception.ApiException;
import com.ibank.repository.AccountRepository;
import com.ibank.repository.BankTransactionRepository;
import com.ibank.service.LedgerService;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LedgerServiceImpl implements LedgerService {

    private final AccountRepository accounts;
    private final BankTransactionRepository transactions;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public BankTransaction debit(
            Account account,
            BigDecimal amount,
            BigDecimal fee,
            TransactionType type,
            TransactionCategory category,
            String description,
            String counterpartName,
            String counterpartAccount
    ) {
        requireActive(account);
        requirePositive(amount);
        BigDecimal safeFee = normalizeFee(fee);
        BigDecimal total = amount.add(safeFee);
        BigDecimal currentBalance = safeBalance(account);

        if (currentBalance.compareTo(total) < 0) {
            throw ApiException.unprocessable("Saldo insuficiente");
        }

        account.setBalance(currentBalance.subtract(total));
        accounts.save(account);

        return transactions.save(build(
                account,
                amount,
                safeFee,
                type,
                category,
                Direction.DEBIT,
                description,
                counterpartName,
                counterpartAccount
        ));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public BankTransaction credit(
            Account account,
            BigDecimal amount,
            TransactionType type,
            TransactionCategory category,
            String description,
            String counterpartName,
            String counterpartAccount
    ) {
        requireActive(account);
        requirePositive(amount);
        BigDecimal currentBalance = safeBalance(account);

        account.setBalance(currentBalance.add(amount));
        accounts.save(account);

        return transactions.save(build(
                account,
                amount,
                BigDecimal.ZERO,
                type,
                category,
                Direction.CREDIT,
                description,
                counterpartName,
                counterpartAccount
        ));
    }

    private BankTransaction build(
            Account account,
            BigDecimal amount,
            BigDecimal fee,
            TransactionType type,
            TransactionCategory category,
            Direction direction,
            String description,
            String counterpartName,
            String counterpartAccount
    ) {
        return BankTransaction.builder()
                .reference("TX" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase())
                .account(account)
                .type(type)
                .direction(direction)
                .category(category)
                .amount(amount)
                .fee(fee)
                .balanceAfter(account.getBalance())
                .description(description)
                .counterpartName(counterpartName)
                .counterpartAccount(counterpartAccount)
                .status(TransactionStatus.COMPLETED)
                .build();
    }

    private BigDecimal safeBalance(Account account) {
        return account.getBalance() == null ? BigDecimal.ZERO : account.getBalance();
    }

    private void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw ApiException.badRequest("O valor deve ser maior que zero");
        }
    }

    private BigDecimal normalizeFee(BigDecimal fee) {
        if (fee == null) {
            return BigDecimal.ZERO;
        }
        if (fee.signum() < 0) {
            throw ApiException.badRequest("A taxa nao pode ser negativa");
        }
        return fee;
    }

    private void requireActive(Account account) {
        if (account == null) {
            throw ApiException.badRequest("A conta e obrigatoria");
        }
        if (!account.isActive()) {
            throw ApiException.unprocessable("A conta " + account.getAccountNumber() + " nao esta ativa");
        }
    }
}
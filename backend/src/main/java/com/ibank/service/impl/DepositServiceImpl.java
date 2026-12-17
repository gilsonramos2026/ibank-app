package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.entity.Deposit;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.deposit.request.DepositRequest;
import com.ibank.dto.deposit.response.DepositResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.DepositMapper;
import com.ibank.repository.DepositRepository;
import com.ibank.service.AccountService;
import com.ibank.service.DepositService;
import com.ibank.service.LedgerService;
import com.ibank.service.MessageService;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepositServiceImpl implements DepositService {

    private final DepositRepository deposits;
    private final AccountService accountService;
    private final LedgerService ledger;
    private final MessageService messages;
    private final AppProperties props;

    @Override
    @Transactional
    public DepositResponse deposit(Long userId, DepositRequest req) {
        if (req == null || req.amount() == null || req.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw ApiException.unprocessable("Informe um valor de depósito válido.");
        }

        BigDecimal limit = props.banking().depositLimit();
        if (limit != null && req.amount().compareTo(limit) > 0) {
            throw ApiException.unprocessable(
                    "Limite de depósito excedido (máximo de " + limit + " por depósito)"
            );
        }

        Account account = accountService.getOwnedForUpdate(userId, req.accountId());

        String methodLabel = req.method().label();
        BankTransaction tx = ledger.credit(
                account,
                req.amount(),
                TransactionType.DEPOSIT,
                TransactionCategory.OTHER,
                "Depósito via " + methodLabel,
                methodLabel,
                null
        );

        Deposit entity = DepositMapper.toEntity(
                req,
                account.getOwner(),
                account,
                account.getCurrency(),
                tx.getReference(),
                tx.getBalanceAfter()
        );
        Deposit saved = deposits.save(entity);

        messages.notifyUser(
                userId,
                "Depósito recebido",
                "Você depositou " + req.amount() + " " + account.getCurrency()
                        + " na conta " + account.getAccountNumber()
                        + ". Ref. " + tx.getReference() + "."
        );

        return DepositMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepositResponse> list(Long userId) {
        return DepositMapper.toResponseList(
                deposits.findTop20ByOwnerIdOrderByCreatedAtDescIdDesc(userId)
        );
    }
}
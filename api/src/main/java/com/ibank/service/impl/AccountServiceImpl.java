package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.AccountType;
import com.ibank.dto.account.request.CreateAccountRequest;
import com.ibank.dto.account.response.AccountLookupResponse;
import com.ibank.dto.account.response.AccountResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.AccountMapper;
import com.ibank.repository.AccountRepository;
import com.ibank.repository.ExchangeRateRepository;
import com.ibank.repository.UserRepository;
import com.ibank.service.AccountService;
import java.security.SecureRandom;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accounts;
    private final UserRepository users;
    private final ExchangeRateRepository rates;
    private final AppProperties props;

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> list(Long userId) {
        return accounts.findByOwnerIdOrderByIdAsc(userId)
                .stream()
                .map(AccountMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AccountResponse create(Long userId, CreateAccountRequest request) {
        User owner = users.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario nao encontrado"));
        return AccountMapper.toResponse(openAccount(owner, request.type(), request.currency()));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse get(Long userId, Long accountId) {
        return AccountMapper.toResponse(getOwned(userId, accountId));
    }

    @Override
    @Transactional
    public AccountResponse close(Long userId, Long accountId) {
        Account account = getOwnedForUpdate(userId, accountId);

        if (!account.isActive()) {
            throw ApiException.unprocessable("A conta ja esta encerrada");
        }
        if (account.getBalance().signum() != 0) {
            throw ApiException.unprocessable("Somente contas com saldo zero podem ser encerradas");
        }
        long activeCount = accounts.findByOwnerIdOrderByIdAsc(userId)
                .stream()
                .filter(Account::isActive)
                .count();
        if (activeCount <= 1) {
            throw ApiException.unprocessable("Voce deve manter pelo menos uma conta ativa");
        }

        account.setActive(false);
        return AccountMapper.toResponse(accounts.save(account));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountLookupResponse lookup(String accountNumber) {
        Account a = accounts.findByAccountNumber(accountNumber)
                .filter(Account::isActive)
                .orElseThrow(() -> ApiException.notFound("Conta nao encontrada"));
        return AccountMapper.toLookupResponse(a, props.banking().bankName());
    }

    @Override
    @Transactional
    public Account openAccount(User owner, AccountType type, String currency) {
        String code = currency.trim().toUpperCase();
        if (!rates.existsByCurrencyCode(code)) {
            throw ApiException.badRequest("Moeda nao suportada: " + code);
        }
        return accounts.save(Account.builder()
                .owner(owner)
                .accountNumber(generateNumber())
                .type(type)
                .currency(code)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Account getOwned(Long userId, Long accountId) {
        return accounts.findByIdAndOwnerId(accountId, userId)
                .orElseThrow(() -> ApiException.notFound("Conta nao encontrada"));
    }

    @Override
    @Transactional
    public Account getOwnedForUpdate(Long userId, Long accountId) {
        getOwned(userId, accountId);
        return accounts.lockById(accountId)
                .orElseThrow(() -> ApiException.notFound("Conta nao encontrada"));
    }

    private String generateNumber() {
        String number;
        do {
            number = "1" + String.format("%09d", RANDOM.nextInt(1_000_000_000));
        } while (accounts.existsByAccountNumber(number));
        return number;
    }
}
package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.Branch;
import com.ibank.domain.entity.Withdrawal;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.domain.enums.WithdrawalStatus;
import com.ibank.dto.withdrawal.request.WithdrawalRequest;
import com.ibank.dto.withdrawal.response.WithdrawalResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.WithdrawalMapper;
import com.ibank.repository.BranchRepository;
import com.ibank.repository.UserRepository;
import com.ibank.repository.WithdrawalRepository;
import com.ibank.service.AccountService;
import com.ibank.service.LedgerService;
import com.ibank.service.MessageService;
import com.ibank.service.WithdrawalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WithdrawalServiceImpl implements WithdrawalService {

    private final WithdrawalRepository withdrawals;
    private final BranchRepository branches;
    private final UserRepository users;
    private final AccountService accountService;
    private final LedgerService ledger;
    private final MessageService messages;
    private final WithdrawalMapper withdrawalMapper;
    private final AppProperties props;
    private final SecureRandom random = new SecureRandom();

    @Override
    @Transactional
    public WithdrawalResponse create(Long userId, WithdrawalRequest req) {
        if (req.amount().compareTo(props.banking().withdrawalLimit()) > 0) {
            throw ApiException.unprocessable("O valor excede o limite de saque de "
                    + props.banking().withdrawalLimit());
        }
        Branch branch = req.branchId() == null ? null : branches.findById(req.branchId())
                .orElseThrow(() -> ApiException.notFound("Agência ou caixa eletrônico não encontrado"));
        Account account = accountService.getOwnedForUpdate(userId, req.accountId());
        ledger.debit(account, req.amount(), BigDecimal.ZERO, TransactionType.WITHDRAWAL,
                TransactionCategory.CASH,
                "Saque sem cartão (" + req.method().name().toLowerCase() + ")", "iBank", null);

        String code = String.format("%06d", random.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plus(24, ChronoUnit.HOURS);

        Withdrawal w = withdrawals.save(withdrawalMapper.toEntity(
                req,
                users.getReferenceById(userId),
                account,
                branch,
                code,
                expiresAt
        ));

        messages.notifyUser(userId, "Código de saque disponível",
                "Use o código " + w.getCode() + " para retirar " + w.getAmount() + " " + w.getCurrency()
                        + " em até 24 horas.");
        return withdrawalMapper.toResponse(w);
    }

    @Override
    @Transactional
    public List<WithdrawalResponse> list(Long userId) {
        List<Withdrawal> all = withdrawals.findByOwnerIdOrderByCreatedAtDesc(userId);
        Instant now = Instant.now();
        for (Withdrawal w : all) {
            if (w.getStatus() == WithdrawalStatus.READY && w.getExpiresAt().isBefore(now)) {
                refund(userId, w, WithdrawalStatus.EXPIRED, "Saque expirado (estorno)");
            }
        }
        return all.stream().map(withdrawalMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public WithdrawalResponse cancel(Long userId, Long withdrawalId) {
        Withdrawal w = withdrawals.findByIdAndOwnerId(withdrawalId, userId)
                .orElseThrow(() -> ApiException.notFound("Saque não encontrado"));
        if (w.getStatus() != WithdrawalStatus.READY) {
            throw ApiException.conflict("O saque já está " + w.getStatus().name().toLowerCase());
        }
        refund(userId, w, WithdrawalStatus.CANCELLED, "Saque cancelado (estorno)");
        return withdrawalMapper.toResponse(w);
    }

    private void refund(Long userId, Withdrawal w, WithdrawalStatus newStatus, String description) {
        Account account = accountService.getOwnedForUpdate(userId, w.getAccount().getId());
        ledger.credit(account, w.getAmount(), TransactionType.DEPOSIT, TransactionCategory.CASH,
                description,
                "iBank", null);
        w.setStatus(newStatus);
    }
}


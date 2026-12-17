package com.ibank.service.impl;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.InterestRate;
import com.ibank.domain.entity.SavingsDeposit;
import com.ibank.domain.enums.SavingsStatus;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.savings.request.OpenSavingsRequest;
import com.ibank.dto.savings.response.CloseSavingsResponse;
import com.ibank.dto.savings.response.SavingsResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.SavingsMapper;
import com.ibank.repository.InterestRateRepository;
import com.ibank.repository.SavingsDepositRepository;
import com.ibank.repository.UserRepository;
import com.ibank.service.AccountService;
import com.ibank.service.LedgerService;
import com.ibank.service.MessageService;
import com.ibank.service.SavingsService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.ibank.utils.InterestCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SavingsServiceImpl implements SavingsService {

    /** Taxa à vista (% a.a.) aplicada quando o depósito é encerrado antes do vencimento. */
    static final BigDecimal EARLY_CLOSE_RATE = new BigDecimal("0.10");

    private final SavingsDepositRepository deposits;
    private final InterestRateRepository rates;
    private final UserRepository users;
    private final AccountService accountService;
    private final LedgerService ledger;
    private final MessageService messages;
    private final SavingsMapper savingsMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SavingsResponse> list(Long userId) {
        return deposits.findByOwnerIdOrderByStatusAscMaturityDateAsc(userId).stream()
                .map(savingsMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SavingsResponse get(Long userId, Long id) {
        return savingsMapper.toResponse(find(userId, id));
    }

    @Override
    @Transactional
    public SavingsResponse open(Long userId, OpenSavingsRequest req) {
        InterestRate rate = rates.findByTermMonths(req.termMonths())
                .orElseThrow(() -> ApiException.badRequest(
                        "Prazo não suportado: " + req.termMonths() + " meses"));

        if (req.amount().compareTo(rate.getMinAmount()) < 0) {
            throw ApiException.unprocessable(
                    "O valor mínimo para este prazo é " + rate.getMinAmount());
        }

        Account account = accountService.getOwnedForUpdate(userId, req.accountId());
        String trimmedName = req.name().trim();

        ledger.debit(account, req.amount(), BigDecimal.ZERO, TransactionType.SAVINGS_DEPOSIT,
                TransactionCategory.SAVINGS, "Poupança: " + trimmedName, "iBank Savings", null);

        LocalDate today = LocalDate.now();
        LocalDate maturityDate = today.plusMonths(rate.getTermMonths());

        SavingsDeposit deposit = deposits.save(savingsMapper.toEntity(
                req,
                users.getReferenceById(userId),
                account,
                account.getCurrency(),
                rate.getAnnualRate(),
                today,
                maturityDate
        ));

        return savingsMapper.toResponse(deposit);
    }

    @Override
    @Transactional
    public CloseSavingsResponse close(Long userId, Long id) {
        SavingsDeposit d = find(userId, id);
        if (d.getStatus() != SavingsStatus.ACTIVE) {
            throw ApiException.conflict("Este investimento já está encerrado");
        }

        LocalDate today = LocalDate.now();
        boolean early = today.isBefore(d.getMaturityDate());
        BigDecimal interest = early
                ? InterestCalculator.interest(d.getPrincipal(), EARLY_CLOSE_RATE, d.getOpenedAt(), today)
                : InterestCalculator.interest(d.getPrincipal(), d.getAnnualRate(), d.getOpenedAt(),
                d.getMaturityDate());
        BigDecimal payout = d.getPrincipal().add(interest);

        Account account = accountService.getOwnedForUpdate(userId, d.getSourceAccount().getId());
        ledger.credit(account, payout, TransactionType.SAVINGS_WITHDRAWAL, TransactionCategory.SAVINGS,
                "Resgate de poupança: " + d.getName(), "iBank Savings", null);

        d.setStatus(SavingsStatus.CLOSED);
        d.setClosedAt(Instant.now());

        messages.notifyUser(userId, "Investimento encerrado",
                "Seu depósito \"" + d.getName() + "\" pagou " + payout + " " + d.getCurrency()
                        + (early ? " (encerramento antecipado, juros reduzidos)." : "."));

        return savingsMapper.toCloseResponse(d, interest, payout, early);
    }

    private SavingsDeposit find(Long userId, Long id) {
        return deposits.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Investimento não encontrado"));
    }
}

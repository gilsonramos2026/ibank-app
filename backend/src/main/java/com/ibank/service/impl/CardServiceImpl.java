package com.ibank.service.impl;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.Card;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.CardBrand;
import com.ibank.domain.enums.CardType;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.card.request.IssueCardRequest;
import com.ibank.dto.card.request.RepayRequest;
import com.ibank.dto.card.response.CardResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.CardMapper;
import com.ibank.repository.CardRepository;
import com.ibank.repository.UserRepository;
import com.ibank.service.AccountService;
import com.ibank.service.CardService;
import com.ibank.service.LedgerService;
import java.math.BigDecimal;
import java.util.List;

import com.ibank.utils.CardNumberGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private static final BigDecimal DEFAULT_CREDIT_LIMIT = new BigDecimal("2000.00");

    private final CardRepository cards;
    private final UserRepository users;
    private final AccountService accountService;
    private final LedgerService ledger;
    private final CardMapper cardMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> list(Long userId) {
        return cards.findByOwnerIdOrderByIdAsc(userId)
                .stream()
                .map(cardMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponse get(Long userId, Long cardId) {
        return cardMapper.toResponse(find(userId, cardId));
    }

    @Override
    @Transactional
    public CardResponse issue(Long userId, IssueCardRequest req) {
        Account account = accountService.getOwned(userId, req.accountId());
        if (!account.isActive()) {
            throw ApiException.unprocessable("Account is not active");
        }
        User owner = users.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        BigDecimal creditLimit = req.type() == CardType.CREDIT ? DEFAULT_CREDIT_LIMIT : BigDecimal.ZERO;
        Card card = issueFor(owner, account, req.type(), req.brand(), creditLimit);
        return cardMapper.toResponse(card);
    }

    @Override
    @Transactional
    public CardResponse setLocked(Long userId, Long cardId, boolean locked) {
        Card card = find(userId, cardId);
        card.setLocked(locked);
        return cardMapper.toResponse(card);
    }

    @Override
    @Transactional
    public CardResponse repay(Long userId, Long cardId, RepayRequest req) {
        if (req.amount() == null || req.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw ApiException.unprocessable("Amount must be greater than zero");
        }

        Card card = find(userId, cardId);
        if (card.getType() != CardType.CREDIT) {
            throw ApiException.unprocessable("Only credit cards have a balance to repay");
        }
        if (req.amount().compareTo(card.getOutstandingBalance()) > 0) {
            throw ApiException.unprocessable("Amount is greater than the outstanding balance");
        }

        Account from = accountService.getOwnedForUpdate(userId, req.accountId());
        if (!from.getCurrency().equals(card.getAccount().getCurrency())) {
            throw ApiException.unprocessable("Pay the card with an account in " + card.getAccount().getCurrency());
        }

        String masked = card.getMaskedNumber();
        String last4 = masked.substring(Math.max(0, masked.length() - 4));

        ledger.debit(
                from,
                req.amount(),
                BigDecimal.ZERO,
                TransactionType.CARD_REPAYMENT,
                TransactionCategory.BILLS,
                "Credit card payment " + last4,
                "iBank Credit Card",
                null
        );

        card.setOutstandingBalance(card.getOutstandingBalance().subtract(req.amount()));
        return cardMapper.toResponse(card);
    }

    @Override
    @Transactional
    public Card issueFor(User owner, Account account, CardType type, CardBrand brand, BigDecimal creditLimit) {
        String pan = CardNumberGenerator.generate(brand);
        boolean credit = type == CardType.CREDIT;
        BigDecimal resolvedLimit = credit
                ? (creditLimit != null && creditLimit.compareTo(BigDecimal.ZERO) > 0 ? creditLimit : DEFAULT_CREDIT_LIMIT)
                : BigDecimal.ZERO;

        IssueCardRequest internalRequest = new IssueCardRequest(
                account.getId(),
                type,
                brand
        );

        Card entity = cardMapper.toEntity(internalRequest, owner, account, CardNumberGenerator.mask(pan));
        entity.setCreditLimit(resolvedLimit);
        return cards.save(entity);
    }

    private Card find(Long userId, Long cardId) {
        return cards.findByIdAndOwnerId(cardId, userId)
                .orElseThrow(() -> ApiException.notFound("Card not found"));
    }
}
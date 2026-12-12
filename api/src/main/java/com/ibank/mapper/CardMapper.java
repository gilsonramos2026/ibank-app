package com.ibank.mapper;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.Card;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.CardType;
import com.ibank.dto.card.request.CardCreateRequest;
import com.ibank.dto.card.request.IssueCardRequest;
import com.ibank.dto.card.response.CardResponse;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class CardMapper {

    private static final BigDecimal DEFAULT_CREDIT_LIMIT = new BigDecimal("2000.00");
    private static final DateTimeFormatter EXPIRY_FORMATTER = DateTimeFormatter.ofPattern("MM/yy");

    public Card toEntity(CardCreateRequest request, User owner, Account account, String maskedNumber) {
        BigDecimal creditLimit = request.creditLimit() != null
                ? request.creditLimit()
                : (request.type() == CardType.CREDIT ? DEFAULT_CREDIT_LIMIT : BigDecimal.ZERO);

        String holderName = (request.holderName() != null && !request.holderName().isBlank())
                ? request.holderName().trim().toUpperCase()
                : owner.getFullName().toUpperCase();

        String expiry = (request.expiry() != null && !request.expiry().isBlank())
                ? request.expiry().trim()
                : YearMonth.now().plusYears(5).format(EXPIRY_FORMATTER);

        return Card.builder()
                .owner(owner)
                .account(account)
                .maskedNumber(maskedNumber)
                .holderName(holderName)
                .expiry(expiry)
                .brand(request.brand())
                .type(request.type())
                .locked(false)
                .creditLimit(creditLimit)
                .outstandingBalance(BigDecimal.ZERO)
                .build();
    }

    public Card toEntity(IssueCardRequest request, User owner, Account account, String maskedNumber) {
        BigDecimal creditLimit = request.type() == CardType.CREDIT ? DEFAULT_CREDIT_LIMIT : BigDecimal.ZERO;

        return Card.builder()
                .owner(owner)
                .account(account)
                .maskedNumber(maskedNumber)
                .holderName(owner.getFullName().toUpperCase())
                .expiry(YearMonth.now().plusYears(5).format(EXPIRY_FORMATTER))
                .brand(request.brand())
                .type(request.type())
                .locked(false)
                .creditLimit(creditLimit)
                .outstandingBalance(BigDecimal.ZERO)
                .build();
    }

    public CardResponse toResponse(Card card) {
        BigDecimal limit = card.getCreditLimit() != null ? card.getCreditLimit() : BigDecimal.ZERO;
        BigDecimal balance = card.getOutstandingBalance() != null ? card.getOutstandingBalance() : BigDecimal.ZERO;
        BigDecimal availableCredit = limit.subtract(balance).max(BigDecimal.ZERO);
        String currency = card.getAccount() != null ? card.getAccount().getCurrency() : null;

        return new CardResponse(
                card.getId(),
                card.getAccount() != null ? card.getAccount().getId() : null,
                card.getMaskedNumber(),
                card.getHolderName(),
                card.getExpiry(),
                card.getBrand(),
                card.getType(),
                card.isLocked(),
                currency,
                limit,
                balance,
                availableCredit
        );
    }
}
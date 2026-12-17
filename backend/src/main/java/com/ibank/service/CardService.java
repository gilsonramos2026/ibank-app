package com.ibank.service;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.Card;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.CardBrand;
import com.ibank.domain.enums.CardType;
import com.ibank.dto.card.request.IssueCardRequest;
import com.ibank.dto.card.request.RepayRequest;
import com.ibank.dto.card.response.CardResponse;
import java.math.BigDecimal;
import java.util.List;

public interface CardService {

    List<CardResponse> list(Long userId);

    CardResponse get(Long userId, Long cardId);

    CardResponse issue(Long userId, IssueCardRequest request);

    CardResponse setLocked(Long userId, Long cardId, boolean locked);

    /** Paga (parte da) fatura de um cartao de credito a partir de uma conta. */
    CardResponse repay(Long userId, Long cardId, RepayRequest request);

    Card issueFor(User owner, Account account, CardType type, CardBrand brand, BigDecimal creditLimit);
}
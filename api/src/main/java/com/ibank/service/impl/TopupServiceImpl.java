package com.ibank.service.impl;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.topUp.request.TopupRequest;
import com.ibank.dto.topUp.response.CarrierResponse;
import com.ibank.dto.topUp.response.TopupResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.TopupMapper;
import com.ibank.service.AccountService;
import com.ibank.service.LedgerService;
import com.ibank.service.TopupService;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TopupServiceImpl implements TopupService {

    private static final List<CarrierResponse> CARRIERS = List.of(
            new CarrierResponse("VIVO", "Vivo"),
            new CarrierResponse("CLARO", "Claro"),
            new CarrierResponse("TIM", "TIM"),
            new CarrierResponse("OI", "Oi"),
            new CarrierResponse("VERIZON", "Verizon"),
            new CarrierResponse("VODAFONE", "Vodafone")
    );

    private final AccountService accountService;
    private final LedgerService ledger;
    private final TopupMapper topupMapper;

    @Override
    public List<CarrierResponse> carriers() {
        return CARRIERS;
    }

    @Override
    @Transactional
    public TopupResponse topup(Long userId, TopupRequest req) {
        CarrierResponse carrier = findCarrier(req.carrier());
        Account account = accountService.getOwnedForUpdate(userId, req.accountId());

        BankTransaction tx = ledger.debit(
                account,
                req.amount(),
                BigDecimal.ZERO,
                TransactionType.MOBILE_TOPUP,
                TransactionCategory.TOPUP,
                "Mobile top-up " + req.phoneNumber(),
                carrier.name(),
                req.phoneNumber()
        );

        return topupMapper.toResponse(tx, account, req, carrier);
    }

    private CarrierResponse findCarrier(String carrierCode) {
        return CARRIERS.stream()
                .filter(c -> c.code().equalsIgnoreCase(carrierCode))
                .findFirst()
                .orElseThrow(() -> ApiException.badRequest("Unknown carrier: " + carrierCode));
    }
}
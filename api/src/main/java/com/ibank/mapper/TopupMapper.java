package com.ibank.mapper;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import java.time.Instant;

import com.ibank.dto.topUp.request.TopupRequest;
import com.ibank.dto.topUp.response.CarrierResponse;
import com.ibank.dto.topUp.response.TopupResponse;
import org.springframework.stereotype.Component;

@Component
public class TopupMapper {

    public TopupResponse toResponse(
            BankTransaction tx,
            Account account,
            TopupRequest req,
            CarrierResponse carrier
    ) {
        Instant createdAt = tx.getCreatedAt() != null ? tx.getCreatedAt() : Instant.now();

        return new TopupResponse(
                tx.getReference(),
                req.phoneNumber(),
                carrier.name(),
                req.amount(),
                account.getCurrency(),
                createdAt
        );
    }

    public CarrierResponse toCarrierResponse(String code, String name) {
        return new CarrierResponse(code, name);
    }
}
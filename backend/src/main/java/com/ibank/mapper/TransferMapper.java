package com.ibank.mapper;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.Transfer;
import com.ibank.dto.transfer.response.TransferResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TransferMapper {

    public TransferResponse toResponse(Transfer transfer, String devOtp) {
        Account from = transfer.getFromAccount();
        BigDecimal amount = transfer.getAmount();
        BigDecimal fee = transfer.getFee();
        BigDecimal total = amount.add(fee);

        return new TransferResponse(
                transfer.getId(),
                transfer.getReference(),
                transfer.getStatus(),
                from.getId(),
                from.getAccountNumber(),
                transfer.getToAccountNumber(),
                transfer.getRecipientName(),
                transfer.getBankName(),
                amount,
                fee,
                total,
                from.getCurrency(),
                transfer.getNote(),
                transfer.isExternalBank(),
                transfer.getCreatedAt(),
                transfer.getExpiresAt(),
                transfer.getTransactionReference(),
                devOtp
        );
    }

    public TransferResponse toResponse(Transfer transfer) {
        return toResponse(transfer, null);
    }
}

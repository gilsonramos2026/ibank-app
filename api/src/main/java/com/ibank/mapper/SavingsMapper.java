package com.ibank.mapper;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.SavingsDeposit;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.SavingsStatus;
import com.ibank.dto.savings.request.OpenSavingsRequest;
import com.ibank.dto.savings.response.CloseSavingsResponse;
import com.ibank.dto.savings.response.SavingsResponse;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.ibank.utils.InterestCalculator;
import org.springframework.stereotype.Component;

@Component
public class SavingsMapper {

    public SavingsDeposit toEntity(
            OpenSavingsRequest request,
            User owner,
            Account sourceAccount,
            String currency,
            BigDecimal annualRate,
            LocalDate openedAt,
            LocalDate maturityDate) {
        if (request == null) {
            return null;
        }
        return SavingsDeposit.builder()
                .owner(owner)
                .sourceAccount(sourceAccount)
                .name(request.name() != null ? request.name().trim() : null)
                .principal(request.amount())
                .currency(currency)
                .termMonths(request.termMonths())
                .annualRate(annualRate)
                .openedAt(openedAt)
                .maturityDate(maturityDate)
                .build();
    }

    public SavingsResponse toResponse(SavingsDeposit deposit) {
        if (deposit == null) {
            return null;
        }
        LocalDate today = LocalDate.now();
        LocalDate accrualEnd = deposit.getStatus() == SavingsStatus.CLOSED
                || today.isAfter(deposit.getMaturityDate())
                ? deposit.getMaturityDate()
                : today;

        BigDecimal accrued = InterestCalculator.interest(
                deposit.getPrincipal(),
                deposit.getAnnualRate(),
                deposit.getOpenedAt(),
                accrualEnd
        );
        BigDecimal projected = InterestCalculator.interest(
                deposit.getPrincipal(),
                deposit.getAnnualRate(),
                deposit.getOpenedAt(),
                deposit.getMaturityDate()
        );

        Long sourceAccountId = deposit.getSourceAccount() != null
                ? deposit.getSourceAccount().getId()
                : null;

        return new SavingsResponse(
                deposit.getId(),
                deposit.getName(),
                deposit.getPrincipal(),
                deposit.getCurrency(),
                deposit.getTermMonths(),
                deposit.getAnnualRate(),
                deposit.getOpenedAt(),
                deposit.getMaturityDate(),
                deposit.getStatus(),
                accrued,
                projected,
                sourceAccountId,
                deposit.getClosedAt()
        );
    }

    public CloseSavingsResponse toCloseResponse(
            SavingsDeposit deposit,
            BigDecimal interest,
            BigDecimal payout,
            boolean early) {
        if (deposit == null) {
            return null;
        }
        return new CloseSavingsResponse(
                toResponse(deposit),
                interest,
                payout,
                early
        );
    }
}

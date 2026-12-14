package com.ibank.mapper;

import com.ibank.domain.entity.InterestRate;
import com.ibank.dto.savings.response.InterestRateResponse;
import org.springframework.stereotype.Component;

@Component
public class InterestRateMapper {

    public InterestRateResponse toResponse(InterestRate rate) {
        if (rate == null) {
            return null;
        }
        return new InterestRateResponse(
                rate.getId(),
                rate.getTermMonths(),
                rate.getAnnualRate(),
                rate.getMinAmount()
        );
    }
}

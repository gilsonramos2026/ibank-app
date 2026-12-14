package com.ibank.service.impl;

import com.ibank.dto.savings.response.InterestRateResponse;
import com.ibank.mapper.InterestRateMapper;
import com.ibank.repository.InterestRateRepository;
import com.ibank.service.InterestRateService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InterestRateServiceImpl implements InterestRateService {

    private final InterestRateRepository rates;
    private final InterestRateMapper interestRateMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InterestRateResponse> list() {
        return rates.findAllByOrderByTermMonthsAsc().stream()
                .map(interestRateMapper::toResponse)
                .toList();
    }
}

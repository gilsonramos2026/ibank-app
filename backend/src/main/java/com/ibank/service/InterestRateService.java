package com.ibank.service;

import com.ibank.dto.savings.response.InterestRateResponse;

import java.util.List;

public interface InterestRateService {
    List<InterestRateResponse> list();
}


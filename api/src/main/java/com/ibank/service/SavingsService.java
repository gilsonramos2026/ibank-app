package com.ibank.service;

import com.ibank.dto.savings.request.OpenSavingsRequest;
import com.ibank.dto.savings.response.CloseSavingsResponse;
import com.ibank.dto.savings.response.SavingsResponse;

import java.util.List;

public interface SavingsService {

    List<SavingsResponse> list(Long userId);

    SavingsResponse get(Long userId, Long id);

    SavingsResponse open(Long userId, OpenSavingsRequest request);

    CloseSavingsResponse close(Long userId, Long id);
}


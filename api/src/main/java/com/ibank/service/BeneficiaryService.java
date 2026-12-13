package com.ibank.service;

import com.ibank.dto.beneficiary.request.BeneficiaryRequest;
import com.ibank.dto.beneficiary.response.BeneficiaryResponse;

import java.util.List;

public interface BeneficiaryService {

    List<BeneficiaryResponse> list(Long userId);

    BeneficiaryResponse create(Long userId, BeneficiaryRequest request);

    BeneficiaryResponse update(Long userId, Long id, BeneficiaryRequest request);

    void delete(Long userId, Long id);
}

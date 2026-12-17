package com.ibank.service;

import com.ibank.dto.topUp.request.TopupRequest;
import com.ibank.dto.topUp.response.CarrierResponse;
import com.ibank.dto.topUp.response.TopupResponse;

import java.util.List;

public interface TopupService {

    List<CarrierResponse> carriers();

    TopupResponse topup(Long userId, TopupRequest request);
}

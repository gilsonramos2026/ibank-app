package com.ibank.service;

import com.ibank.dto.common.response.PageResponse;
import com.ibank.dto.transaction.request.TransactionFilter;
import com.ibank.dto.transaction.response.TransactionResponse;
import org.springframework.data.domain.Pageable;

public interface TransactionService {

    PageResponse<TransactionResponse> search(Long userId, TransactionFilter filter, Pageable pageable);

    TransactionResponse get(Long userId, Long transactionId);
}

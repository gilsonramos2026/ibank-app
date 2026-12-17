package com.ibank.service;

import com.ibank.domain.enums.BillType;
import com.ibank.dto.bill.request.PayBillRequest;
import com.ibank.dto.bill.response.BillTypeResponse;
import com.ibank.dto.bill.response.InvoiceResponse;
import com.ibank.dto.bill.response.PayBillResponse;

import java.util.List;

public interface BillService {

    List<BillTypeResponse> types();

    InvoiceResponse lookup(BillType type, String customerCode);

    PayBillResponse pay(Long userId, PayBillRequest request);
}


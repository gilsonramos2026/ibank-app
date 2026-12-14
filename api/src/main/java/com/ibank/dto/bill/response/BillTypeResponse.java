package com.ibank.dto.bill.response;

import com.ibank.domain.enums.BillType;

public record BillTypeResponse(
        BillType code,
        String label
) {}
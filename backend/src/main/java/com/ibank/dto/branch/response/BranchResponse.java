package com.ibank.dto.branch.response;

import com.ibank.domain.enums.BranchType;

public record BranchResponse(
        Long id,
        String name,
        BranchType type,
        String address,
        String city,
        double latitude,
        double longitude,
        String phone,
        String openingHours
) {
}

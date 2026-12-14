package com.ibank.mapper;

import com.ibank.domain.entity.Branch;
import com.ibank.dto.branch.request.BranchRequest;
import com.ibank.dto.branch.response.BranchResponse;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {

    public Branch toEntity(BranchRequest request) {
        if (request == null) {
            return null;
        }
        return Branch.builder()
                .name(request.name())
                .type(request.type())
                .address(request.address())
                .city(request.city())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .phone(request.phone())
                .openingHours(request.openingHours())
                .build();
    }

    public void updateEntity(Branch branch, BranchRequest request) {
        if (branch == null || request == null) {
            return;
        }
        branch.setName(request.name());
        branch.setType(request.type());
        branch.setAddress(request.address());
        branch.setCity(request.city());
        branch.setLatitude(request.latitude());
        branch.setLongitude(request.longitude());
        branch.setPhone(request.phone());
        branch.setOpeningHours(request.openingHours());
    }

    public BranchResponse toResponse(Branch branch) {
        if (branch == null) {
            return null;
        }
        return new BranchResponse(
                branch.getId(),
                branch.getName(),
                branch.getType(),
                branch.getAddress(),
                branch.getCity(),
                branch.getLatitude(),
                branch.getLongitude(),
                branch.getPhone(),
                branch.getOpeningHours()
        );
    }
}
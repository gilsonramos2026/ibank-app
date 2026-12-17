package com.ibank.mapper;

import com.ibank.domain.entity.Beneficiary;
import com.ibank.domain.entity.User;
import com.ibank.dto.beneficiary.request.BeneficiaryRequest;
import com.ibank.dto.beneficiary.response.BeneficiaryResponse;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryMapper {

    public Beneficiary toEntity(BeneficiaryRequest request, User owner) {
        return Beneficiary.builder()
                .owner(owner)
                .name(request.name().trim())
                .accountNumber(request.accountNumber().trim())
                .bankName(request.bankName() != null ? request.bankName() : null)
                .phone(request.phone() != null ? request.phone().trim() : null)
                .favorite(request.favorite())
                .build();
    }

    public BeneficiaryResponse toResponse(Beneficiary beneficiary) {
        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getName(),
                beneficiary.getAccountNumber(),
                beneficiary.getBankName(),
                beneficiary.getPhone(),
                beneficiary.isFavorite(),
                beneficiary.getCreatedAt()
            );

        }

    public void updateEntity(BeneficiaryRequest request,Beneficiary beneficiary) {
        beneficiary.setName(request.name().trim());
        beneficiary.setAccountNumber(request.accountNumber().trim());
        beneficiary.setBankName(request.bankName() != null ? request.bankName().trim() : null);
        beneficiary.setPhone(request.phone() != null ? request.phone().trim() : null);
        beneficiary.setFavorite(request.favorite());
    }
}

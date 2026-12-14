package com.ibank.service.impl;

import com.ibank.domain.entity.Beneficiary;
import com.ibank.domain.entity.User;
import com.ibank.dto.beneficiary.request.BeneficiaryRequest;
import com.ibank.dto.beneficiary.response.BeneficiaryResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.BeneficiaryMapper;
import com.ibank.repository.BeneficiaryRepository;
import com.ibank.repository.UserRepository;
import com.ibank.service.BeneficiaryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BeneficiaryServiceImpl implements BeneficiaryService {

    private final BeneficiaryRepository beneficiaries;
    private final UserRepository users;
    private final BeneficiaryMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> list(Long userId) {
        return beneficiaries.findByOwnerIdOrderByFavoriteDescNameAsc(userId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public BeneficiaryResponse create(Long userId, BeneficiaryRequest req) {
        String normalizedAccount = req.accountNumber().trim();

        if (beneficiaries.existsByOwnerIdAndAccountNumber(userId, normalizedAccount)) {
            throw ApiException.conflict("Este beneficiário já está salvo");
        }

        User owner = users.getReferenceById(userId);
        Beneficiary saved = beneficiaries.save(mapper.toEntity(req, owner));
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BeneficiaryResponse update(Long userId, Long id, BeneficiaryRequest req) {
        Beneficiary beneficiary = find(userId, id);
        String normalizedAccount = req.accountNumber().trim();

        if (!beneficiary.getAccountNumber().equals(normalizedAccount)
                && beneficiaries.existsByOwnerIdAndAccountNumber(userId, normalizedAccount)) {
            throw ApiException.conflict("Outro beneficiário já utiliza este número de conta");
        }

        beneficiary.setName(req.name().trim());
        beneficiary.setAccountNumber(normalizedAccount);
        beneficiary.setBankName(req.bankName() != null ? req.bankName().trim() : null);
        beneficiary.setPhone(req.phone() != null ? req.phone().trim() : null);
        beneficiary.setFavorite(req.favorite());

        return mapper.toResponse(beneficiary);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long id) {
        beneficiaries.delete(find(userId, id));
    }

    private Beneficiary find(Long userId, Long id) {
        return beneficiaries.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Beneficiário não encontrado"));
    }
}
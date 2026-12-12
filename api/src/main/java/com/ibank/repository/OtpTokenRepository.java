package com.ibank.controller;

import com.ibank.domain.entity.OtpToken;
import com.ibank.domain.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {

    Optional<OtpToken> findFirstByEmailAndPurposeAndReferenceIdAndUsedFalseOrderByIdDesc(
            String email, OtpPurpose purpose, Long referenceId);

    List<OtpToken> findByEmailAndPurposeAndReferenceIdAndUsedFalse(
            String email, OtpPurpose purpose, Long referenceId);
}


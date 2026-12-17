package com.ibank.repository;

import com.ibank.domain.entity.BiometricCredential;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BiometricCredentialRepository extends JpaRepository<BiometricCredential, Long> {

    List<BiometricCredential> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<BiometricCredential> findByCredentialId(String credentialId);

    Optional<BiometricCredential> findByIdAndUserId(Long id, Long userId);

    boolean existsByCredentialId(String credentialId);

    long countByUserId(Long userId);
}


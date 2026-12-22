package com.hadith.models.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hadith.models.entities.RecoveryCode;

public interface RecoveryCodeRepo extends JpaRepository<RecoveryCode, Long> {
    
    Optional<RecoveryCode> findByUserIdAndCodeHashAndUsedAtIsNull(Long user, String codeHash);

    void deleteByUserId(Long userId);
    
}

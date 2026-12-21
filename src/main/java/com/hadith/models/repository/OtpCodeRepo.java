package com.hadith.models.repository;

import java.time.Instant;
import java.util.Optional;

import com.hadith.models.entities.OtpCode;
import com.hadith.models.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OtpCodeRepo extends JpaRepository<OtpCode, Long> {
    
    Optional<OtpCode> findFirstByUserIdAndPurposeOrderByIdDesc(Long userId, OtpPurpose purpose);

    Optional<OtpCode> findFirstByUserIdAndPurposeAndUsedAtIsNullOrderByIdDesc(Long userId, OtpPurpose purpose);

    @Modifying
    @Query("UPDATE OtpCode o SET o.usedAt = :now WHERE o.user.id = :userId AND o.purpose = :purpose AND o.usedAt IS NULL")
    void invalidateActive(@Param("userId") Long userId, @Param("purpose") OtpPurpose purpose, @Param("now") Instant now);
}

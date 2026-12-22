package com.hadith.services;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hadith.exceptions.BadRequestException;
import com.hadith.exceptions.TooManyRequestException;
import com.hadith.models.entities.AppUser;
import com.hadith.models.entities.OtpCode;
import com.hadith.models.enums.OtpPurpose;
import com.hadith.models.repository.OtpCodeRepo;
import com.hadith.security.CodeHasher;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpService {
     
    private static final int MAX_ATTEMPTS = 5;
    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
    private static final String INVALID = "Kode OTP tidak valid atau kedaluwarsa";

    private final OtpCodeRepo repo;
    private final CodeHasher hasher;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.otp.ttl-minutes:10}")
    private long ttlMinutes;

    @Transactional
    public String issue(AppUser user, OtpPurpose purpose){
        Instant now = Instant.now();

        repo.findFirstByUserIdAndPurposeOrderByIdDesc(user.getId(), purpose).filter(o -> o.getCreatedAt().plus(RESEND_COOLDOWN).isAfter(now)).ifPresent(o -> {
            throw new TooManyRequestException("Tunggu sebentar sebelum meminta kode baru");
        });

        repo.invalidateActive(user.getId(), purpose, now);

        String code = String.format("%06d", random.nextInt(1_000_000));
        OtpCode otp = new OtpCode();
        otp.setUser(user);
        otp.setPurpose(purpose);
        otp.setCodeHash(hasher.hash(code));
        otp.setExpiresAt(now.plus(Duration.ofMinutes(ttlMinutes)));
        repo.save(otp);
        return code;
    }

    @Transactional(noRollbackFor = BadRequestException.class)
    public void verify(AppUser user, OtpPurpose purpose, String code){
        Instant now = Instant.now();
        OtpCode otp = repo.findFirstByUserIdAndPurposeAndUsedAtIsNullOrderByIdDesc(user.getId(), purpose).orElseThrow(() -> new BadRequestException(INVALID));

        if(otp.getExpiresAt().isBefore(now) || otp.getAttempts() >= MAX_ATTEMPTS){
            throw new BadRequestException(INVALID);
        }

        if(!hasher.matches(code, otp.getCodeHash())){
            otp.setAttempts(otp.getAttempts() + 1);
            throw new BadRequestException(INVALID);
        }

        otp.setUsedAt(now);

    }
}

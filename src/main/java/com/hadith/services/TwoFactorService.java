package com.hadith.services;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hadith.dto.authentication.TwoFactorSetupResponse;
import com.hadith.exceptions.ResourceNotFoundException;
import com.hadith.exceptions.TooManyRequestException;
import com.hadith.exceptions.BadRequestException;
import com.hadith.models.entities.AppUser;
import com.hadith.models.entities.RecoveryCode;
import com.hadith.models.repository.AppUserRepo;
import com.hadith.models.repository.RecoveryCodeRepo;
import com.hadith.security.CodeHasher;
import com.hadith.security.SecretCrypto;
import com.hadith.security.Totp;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TwoFactorService {
    
    private static final int MAX_FAILED = 5;
    private static final Duration LOCK = Duration.ofMinutes(5);
    private static final String RC_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final AppUserRepo userRepo;
    private final RecoveryCodeRepo recoveryCodeRepo;
    private final SecretCrypto crypto;
    private final CodeHasher hasher;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.totp.issuer:E-Hadith}")
    private String issuer;

    private AppUser load(Long userId){
        return userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));
    }

    @Transactional
    public TwoFactorSetupResponse setup(Long userId){
        AppUser u = load(userId);
        if(u.isTotpEnabled()){
            throw new BadRequestException("2FA sudah aktif");
        }
        byte[] secret = Totp.newSecret();
        u.setTotpSecretEncrypted(crypto.encrypt(secret));
        u.setTotpLastUsedStep(null);
        return new TwoFactorSetupResponse(Totp.base32(secret), Totp.uri(issuer, u.getEmail(), secret));
    }

    private boolean matchTotp(AppUser u, String input){
        if(u.getTotpSecretEncrypted() == null || !input.matches("\\d{6}")){
            return false;
        }
        long last = u.getTotpLastUsedStep() == null ? -1 : u.getTotpLastUsedStep();
        long step = Totp.verify(crypto.decrypt(u.getTotpSecretEncrypted()), input, last);
        if(step < 0){
            return false;
        }
        u.setTotpLastUsedStep(step);
        return true;
    }

    private boolean matchRecovery(AppUser u, String input){
        if(!u.isTotpEnabled()){
            return false;
        }
        String normalized = input.replace("-", "").toUpperCase();
        if(normalized.length() != 10){
            return false;
        }
        return recoveryCodeRepo.findByUserIdAndCodeHashAndUsedAtIsNull(u.getId(), hasher.hash(normalized)).map(rc -> {rc.setUsedAt(Instant.now());
        return true;
        }).orElse(false);
    }

    @Transactional(noRollbackFor = { BadRequestException.class, TooManyRequestException.class})
    public void assertValid(AppUser u, String code){
        Instant now = Instant.now();
        if(u.getTotpLockedUntil() != null && u.getTotpLockedUntil().isAfter(now)) {
            throw new TooManyRequestException("Terlalu banyak percobaan, coba lagi nanti");
        }
        String input = code == null ? "" : code.trim();

        if(!(matchTotp(u, input) || matchRecovery(u, input))){
            int n = u.getTotpFailedAttempts() + 1;
            if(n >= MAX_FAILED) {
                u.setTotpLockedUntil(now.plus(LOCK));
                n = 0;
            }
            u.setTotpFailedAttempts(n);
            throw new BadRequestException("Kode tidak valid");
        }
        u.setTotpFailedAttempts(0);
        u.setTotpLockedUntil(null);
    }

    private List<String> generateRecoveryCodes(AppUser u){
        recoveryCodeRepo.deleteByUserId(u.getId());
        List<String> out = new ArrayList<>();
        for(int i = 0; i < 8; i++){
            StringBuilder sb = new StringBuilder();
            for(int j = 0; j < 10; j++){
                sb.append(RC_ALPHABET.charAt(random.nextInt(RC_ALPHABET.length())));
            }
            String raw = sb.toString();
            RecoveryCode rc = new RecoveryCode();
            rc.setUser(u);
            rc.setCodeHash(hasher.hash(raw));
            recoveryCodeRepo.save(rc);
            out.add(raw.substring(0, 5) + "-" + raw.substring(5));
        }
        return out;
    }

    @Transactional(noRollbackFor = { BadRequestException.class, TooManyRequestException.class})
    public List<String> enable(Long userId, String code){
        AppUser u = load(userId);
        if(u.isTotpEnabled()){
            throw new BadRequestException("2FA sudah aktif");
        }
        if(u.getTotpSecretEncrypted() == null){
            throw new BadRequestException("Jalankan setup 2FA terlebih dahulu");
        }
        assertValid(u, code);
        u.setTotpEnabled(true);
        return generateRecoveryCodes(u);
    }

    @Transactional(noRollbackFor = { BadRequestException.class, TooManyRequestException.class})
    public void disable(Long userId, String code){
        AppUser u = load(userId);
        if(!u.isTotpEnabled()){
            throw new BadRequestException("2FA belum aktif");
        }
        assertValid(u, code);
        u.setTotpEnabled(false);
        u.setTotpSecretEncrypted(null);
        u.setTotpLastUsedStep(null);
        recoveryCodeRepo.deleteByUserId(u.getId());
    }
}

package com.hadith.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hadith.dto.authentication.AuthResponse;
import com.hadith.exceptions.UnauthorizedException;
import com.hadith.models.entities.AppUser;
import com.hadith.models.entities.RefreshToken;
import com.hadith.models.repository.RefreshTokenRepo;
import com.hadith.security.JwtService;

import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {
    
    private final RefreshTokenRepo repo;
    private final JwtService jwtService;
    private final Duration ttl;
    private final SecureRandom random = new SecureRandom();

    private String hash(String raw){
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public RefreshTokenService(RefreshTokenRepo repo, JwtService jwtService, @Value("${app.refresh.ttl-days:14}") long ttlDays){
        this.repo = repo;
        this.jwtService = jwtService;
        this.ttl = Duration.ofDays(ttlDays);
    }

    @Transactional
    public String issue(AppUser user){
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken t = new RefreshToken();
        t.setTokenHash(hash(raw));
        t.setUser(user);
        t.setExpiresAt(Instant.now().plus(ttl));
        repo.save(t);
        return raw;
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthResponse refresh(String raw) {
        RefreshToken t = repo.findByTokenHash(hash(raw))
        .orElseThrow(() -> new UnauthorizedException("Refresh token tidak valid"));

        if(t.getRevokedAt() != null){
            repo.revokeAllByUser(t.getUser().getId(), Instant.now());
            throw new UnauthorizedException("Refresh token tidak valid");
        }
        if(t.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token kedaluwarsa");
        }
        AppUser user = t.getUser();
        if(!user.isEnabled()){
            throw new UnauthorizedException("Akun dinonaktifkan");
        }

        t.setRevokedAt(Instant.now());
        return new AuthResponse(jwtService.generate(user), issue(user), "Bearer", jwtService.accessTtlSeconds());
    }

    @Transactional
    public void logout(String raw){
        repo.findByTokenHash(hash(raw)).ifPresent(t -> t.setRevokedAt(Instant.now()));
    }
}

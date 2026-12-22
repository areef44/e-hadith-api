package com.hadith.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hadith.exceptions.UnauthorizedException;
import com.hadith.models.entities.AppUser;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey key;
    private final long accessTtlMinutes;

    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.access-ttl-minutes:15}") long accessTtlMinutes){
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessTtlMinutes = accessTtlMinutes;
    }

    public String generate(AppUser user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(String.valueOf(user.getId())).claim("email", user.getEmail()).claim("role", user.getRole().name()).issuedAt(Date.from(now)).expiration(Date.from(now.plus(accessTtlMinutes, ChronoUnit.MINUTES))).signWith(key).compact();
    }

    public Claims parse(String token){
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public long accessTtlSeconds(){
        return accessTtlMinutes * 60;
    }

    public String generateMfaToken(AppUser user){
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(String.valueOf(user.getId()))
            .claim("purpose", "mfa")
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(5, ChronoUnit.MINUTES)))
            .signWith(key)
            .compact();
    }

    public Long parseMfaToken(String token){
        try {
            Claims c = parse(token);
            if(!"mfa".equals(c.get("purpose", String.class))){
                throw new UnauthorizedException("Sesi login tidak valid atau kedaluwarsa");
            }
            return Long.valueOf(c.getSubject());
        } catch (Exception e) {
            throw new UnauthorizedException("Sesi login tidak valid atau kedaluwarsa");
        }
    }
}

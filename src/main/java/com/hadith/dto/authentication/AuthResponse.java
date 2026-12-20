package com.hadith.dto.authentication;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn) {
}

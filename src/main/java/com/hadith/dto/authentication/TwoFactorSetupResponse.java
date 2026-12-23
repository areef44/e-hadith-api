package com.hadith.dto.authentication;

public record TwoFactorSetupResponse(String secret, String otpauthUri) {
    
}

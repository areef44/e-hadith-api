package com.hadith.dto.authentication;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        boolean mfaRequired,
        String mfaToken
) {
                public AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresIn){
                        this(accessToken, refreshToken, tokenType, expiresIn, false, null);
                }

                public static AuthResponse mfa(String mfaToken) {
                        return new AuthResponse(null,null, null, 0, true, mfaToken);
                }
}

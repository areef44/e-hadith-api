package com.hadith.dto.authentication;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshRequest {
    
    @NotBlank(message = "Refresh token wajib diisi")
    private String refreshToken;
}



package com.hadith.dto.authentication;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyEmailRequest {
    
    @NotBlank(message = "Email wajib diisi")
    private String email;

    @NotBlank(message = "Kode OTP wajib diisi")
    @Pattern(regexp = "\\d{6}", message = "Kode OTP harus 6 digit")
    private String code;
}

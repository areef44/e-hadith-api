package com.hadith.dto.authentication;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResendOtpRequest {
    
    @NotBlank(message = "Email wajib diisi")
    private String email;

}

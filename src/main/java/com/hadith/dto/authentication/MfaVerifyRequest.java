package com.hadith.dto.authentication;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MfaVerifyRequest {
    
    @NotBlank(message = "mfaToken wajib diisi")
    private String mfaToken;

    @NotBlank(message = "Kode wajib diisi")
    @Size(max = 20, message = "Kode terlalu panjang")
    private String code;

}

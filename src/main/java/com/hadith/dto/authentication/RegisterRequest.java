package com.hadith.dto.authentication;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    
    @NotBlank(message = "Nama wajib diisi")
    @Size(max = 100, message = "Nama Maksimal 100 karakter")
    private String name;

    @NotBlank(message = "Email wajib diisi")
    @Email(message = "Format email tidak valid")
    @Size(max=255, message = "Email Maksimal 255 karakter")
    private String email;

    @NotBlank(message = "Password wajib diisi")
    @Size(min = 8, max = 72, message = "Password 8-72 karakter")
    private String password;
    
}

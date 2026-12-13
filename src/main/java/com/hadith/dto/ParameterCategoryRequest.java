package com.hadith.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParameterCategoryRequest {
    
    @NotBlank(message = "Code Wajib Diisi")
    @Size(max = 50, message = "Code maksimal 50 karakter")
    private String code;

    @NotBlank(message = "Nama Parameter Kategori Wajib Diisi")
    @Size(max = 100, message = "Nama maksimal 100 karakter")
    private String name;


    @NotEmpty(message = "Description Wajib Diisi")
    private String description;

    private Boolean allowAdd = true;

    private Boolean isActive = true;

}

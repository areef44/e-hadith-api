package com.hadith.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParameterCategoryRequest {
    
    private Long id;
    
    @NotBlank(message = "Code Wajib Diisi")
    @Size(max = 25, message = "Code maksimal 25 karakter")
    private String code;

    @NotBlank(message = "Nama Parameter Kategori Wajib Diisi")
    @Size(max = 100, message = "Nama maksimal 100 karakter")
    private String name;


    @NotBlank(message = "Description Wajib Diisi")
    @Size(max = 255, message = "Description maksimal 255 karakter")
    private String description;

    private Boolean allowAdd = true;

    private Boolean isActive = true;

}

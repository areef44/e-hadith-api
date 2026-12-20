package com.hadith.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IdRequest {

    @NotNull(message = "Id wajib diisi")
    private Long id;
}

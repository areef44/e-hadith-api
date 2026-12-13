package com.hadith.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParameterQueryFilterRequest {
    private String name;
    private Boolean isActive;

    @Min(0)
    private Integer page = 0;

    @Min(1)
    @Max(100)
    private Integer size = 10;

    private String sortBy = "name";

    @Pattern(regexp = "(?i)ASC|DESC", message = "sortDirection harus ASC atau DESC")
    private String sortDirection = "ASC";
}

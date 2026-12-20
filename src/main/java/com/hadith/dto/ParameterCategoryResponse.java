package com.hadith.dto;

public record ParameterCategoryResponse(Long id,
        String code,
        String name,
        String description,
        Boolean allowAdd,
        Boolean inUse,
        Boolean isActive) {
}

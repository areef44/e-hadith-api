package com.hadith.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiSuccessResponse<T>(
        boolean status,
        String message,
        T data,
        Instant timestamp) {

    public static ApiSuccessResponse<Void> ok(String message) {
            return new ApiSuccessResponse<Void>(true, message, null, Instant.now());
        }

    public static <T> ApiSuccessResponse<T> ok(String message, T data) {
        return new ApiSuccessResponse<>(true, message, data, Instant.now());
    }
}

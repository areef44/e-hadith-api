package com.hadith.dto;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        boolean status,
        List<String> error,
        String path,
        Instant timestamp) {

}

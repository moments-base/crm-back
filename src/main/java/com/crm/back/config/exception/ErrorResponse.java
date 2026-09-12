package com.crm.back.config.exception;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        List<FieldErrorDetail> fieldErrors
) {
    @Builder
    public record FieldErrorDetail(
            String field,
            String reason
    ) {
    }
}

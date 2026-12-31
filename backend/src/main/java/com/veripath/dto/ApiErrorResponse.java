package com.veripath.dto;

import java.time.Instant;
import java.util.List;

/** A stable, non-sensitive error payload returned by the REST API. */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldErrorDetail> fieldErrors
) {
    public ApiErrorResponse {
        fieldErrors = fieldErrors == null ? List.of() : List.copyOf(fieldErrors);
    }

    public record FieldErrorDetail(String field, String message) {
    }
}

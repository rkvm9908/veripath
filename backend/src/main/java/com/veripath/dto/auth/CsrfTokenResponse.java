package com.veripath.dto.auth;

public record CsrfTokenResponse(
        String headerName,
        String parameterName,
        String token
) {
}
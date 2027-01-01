package com.veripath.dto.auth;

public record GoogleLoginResponse(
        boolean success,
        AuthUserResponse data,
        String message
) {
}
package com.veripath.dto.auth;

import com.veripath.entity.AppUser;

import java.util.UUID;

public record AuthUserResponse(
        UUID id,
        String email,
        String fullName,
        String profileImageUrl
) {

    public static AuthUserResponse from(AppUser user) {
        return new AuthUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getProfileImageUrl()
        );
    }
}
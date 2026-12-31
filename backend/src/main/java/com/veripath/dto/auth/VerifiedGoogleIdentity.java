package com.veripath.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Internal identity data created only after successful Google ID-token
 * verification by the backend.
 *
 * Never bind this DTO directly to a public HTTP request.
 */
public record VerifiedGoogleIdentity(

        @NotBlank
        @Size(max = 255)
        String googleSubject,

        @NotBlank
        @Email
        @Size(max = 320)
        String email,

        @NotBlank
        @Size(max = 150)
        String fullName,

        String profileImageUrl
) {
}
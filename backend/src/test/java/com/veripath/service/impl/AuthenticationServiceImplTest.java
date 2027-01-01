package com.veripath.service.impl;

import com.veripath.dto.auth.VerifiedGoogleIdentity;
import com.veripath.entity.AppUser;
import com.veripath.security.GoogleTokenVerifier;
import com.veripath.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private GoogleTokenVerifier googleTokenVerifier;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    void shouldVerifyGoogleTokenBeforeRegisteringUser() {

        VerifiedGoogleIdentity identity = new VerifiedGoogleIdentity(
                "google-sub-123",
                "user@example.com",
                "Example User",
                null
        );

        AppUser user = new AppUser();

        when(googleTokenVerifier.verify("valid-token"))
                .thenReturn(identity);

        when(userService.registerOrUpdateVerifiedIdentity(identity))
                .thenReturn(user);

        AppUser result =
                authenticationService.authenticateWithGoogle("valid-token");

        assertSame(user, result);

        verify(googleTokenVerifier).verify("valid-token");
        verify(userService).registerOrUpdateVerifiedIdentity(identity);
    }

    @Test
    void shouldNotRegisterUserWhenTokenVerificationFails() {

        when(googleTokenVerifier.verify("invalid-token"))
                .thenThrow(new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.UNAUTHORIZED
                ));

        org.junit.jupiter.api.Assertions.assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> authenticationService.authenticateWithGoogle("invalid-token")
        );

        verifyNoInteractions(userService);
    }
}
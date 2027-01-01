package com.veripath.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;

import com.veripath.dto.auth.VerifiedGoogleIdentity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GoogleTokenVerifierServiceTest {

    @Mock
    private GoogleIdTokenVerifier verifier;

    @Mock
    private GoogleIdToken googleIdToken;

    @Mock
    private GoogleIdToken.Payload payload;

    private GoogleTokenVerifierService service;

    @BeforeEach
    void setUp() {
        service = new GoogleTokenVerifierService(verifier);
    }

    @Test
    void shouldReturnVerifiedIdentityForValidToken() throws Exception {

        when(verifier.verify("valid-token"))
                .thenReturn(googleIdToken);

        when(googleIdToken.getPayload())
                .thenReturn(payload);

        when(payload.getSubject())
                .thenReturn("google-sub-123");

        when(payload.getEmail())
                .thenReturn("user@example.com");

        when(payload.get("email_verified"))
                .thenReturn(Boolean.TRUE);

        when(payload.get("name"))
                .thenReturn("Example User");

        when(payload.get("picture"))
                .thenReturn("https://example.com/avatar.png");

        VerifiedGoogleIdentity identity =
                service.verify("valid-token");

        assertEquals("google-sub-123", identity.googleSubject());
        assertEquals("user@example.com", identity.email());
        assertEquals("Example User", identity.fullName());
        assertEquals(
                "https://example.com/avatar.png",
                identity.profileImageUrl()
        );
    }

    @Test
    void shouldRejectInvalidGoogleToken() throws Exception {

        when(verifier.verify("invalid-token"))
                .thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.verify("invalid-token")
        );

        assertEquals(401, exception.getStatusCode().value());
    }

    @Test
    void shouldRejectUnverifiedEmail() throws Exception {

        when(verifier.verify("token"))
                .thenReturn(googleIdToken);

        when(googleIdToken.getPayload())
                .thenReturn(payload);

        when(payload.getSubject())
                .thenReturn("google-sub-123");

        when(payload.getEmail())
                .thenReturn("user@example.com");

        when(payload.get("email_verified"))
                .thenReturn(Boolean.FALSE);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.verify("token")
        );

        assertEquals(401, exception.getStatusCode().value());
    }

    @Test
    void shouldReturnServiceUnavailableWhenGoogleKeysCannotBeFetched()
            throws Exception {

        when(verifier.verify("token"))
                .thenThrow(new IOException("Google keys unavailable"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.verify("token")
        );

        assertEquals(503, exception.getStatusCode().value());
    }
}
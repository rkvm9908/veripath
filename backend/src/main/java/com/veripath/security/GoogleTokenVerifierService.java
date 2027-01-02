package com.veripath.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.veripath.dto.auth.VerifiedGoogleIdentity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Component
public class GoogleTokenVerifierService implements GoogleTokenVerifier {

    private final GoogleIdTokenVerifier verifier;
    @Autowired
    public GoogleTokenVerifierService(
            @Value("${app.google.client-id:}") String clientId
    ) {
        if (!StringUtils.hasText(clientId)) {
            this.verifier = null;
            return;
        }

        this.verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance()
        )
                .setAudience(List.of(clientId.trim()))
                .build();
    }

    GoogleTokenVerifierService(GoogleIdTokenVerifier verifier) {
        this.verifier = verifier;
    }

    @Override
    public VerifiedGoogleIdentity verify(String idToken) {

        if (!StringUtils.hasText(idToken)) {
            throw unauthorized();
        }

        if (verifier == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Google authentication is not configured."
            );
        }

        try {
            GoogleIdToken googleIdToken = verifier.verify(idToken);

            if (googleIdToken == null) {
                throw unauthorized();
            }

            GoogleIdToken.Payload payload = googleIdToken.getPayload();

            String subject = payload.getSubject();
            String email = payload.getEmail();

            Object emailVerifiedClaim = payload.get("email_verified");
            Object nameClaim = payload.get("name");
            Object pictureClaim = payload.get("picture");

            String fullName = nameClaim instanceof String name
                    ? name
                    : null;

            String profileImageUrl = pictureClaim instanceof String picture
                    ? picture
                    : null;

            if (!Boolean.TRUE.equals(emailVerifiedClaim)
                    || !StringUtils.hasText(subject)
                    || !StringUtils.hasText(email)
                    || !StringUtils.hasText(fullName)) {
                throw unauthorized();
            }

            return new VerifiedGoogleIdentity(
                    subject,
                    email,
                    fullName,
                    profileImageUrl
            );

        } catch (IOException exception) {
            // Google signing keys could not be reached.
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Google authentication is temporarily unavailable."
            );

        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw unauthorized();
        }
    }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Google ID token is invalid or expired."
        );
    }
}
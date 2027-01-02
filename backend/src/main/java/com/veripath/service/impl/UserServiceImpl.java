
package com.veripath.service.impl;

import com.veripath.dto.auth.VerifiedGoogleIdentity;
import com.veripath.entity.AppUser;
import com.veripath.repository.AppUserRepository;
import com.veripath.security.TesterAccessPolicy;
import com.veripath.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final AppUserRepository appUserRepository;
    private final TesterAccessPolicy testerAccessPolicy;

    public UserServiceImpl(
            AppUserRepository appUserRepository,
            TesterAccessPolicy testerAccessPolicy
    ) {
        this.appUserRepository = appUserRepository;
        this.testerAccessPolicy = testerAccessPolicy;
    }

    @Override
    public Optional<AppUser> findByGoogleSubject(String googleSubject) {
        if (!StringUtils.hasText(googleSubject)) {
            return Optional.empty();
        }

        return appUserRepository.findByGoogleSubject(
                googleSubject.trim()
        );
    }

    @Override
    @Transactional
    public AppUser registerOrUpdateVerifiedIdentity(
            VerifiedGoogleIdentity identity
    ) {
        if (identity == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verified identity is required."
            );
        }

        String googleSubject = normalizeRequired(
                identity.googleSubject(),
                "Google subject",
                255
        );

        String email = normalizeRequired(
                identity.email(),
                "Email",
                320
        ).toLowerCase(Locale.ROOT);

        /*
         * Enforce access for both new and existing accounts.
         * This must happen before any user lookup or persistence.
         */
        if (!testerAccessPolicy.isAllowed(email)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access is restricted to approved testers."
            );
        }

        String fullName = normalizeRequired(
                identity.fullName(),
                "Full name",
                150
        );

        String profileImageUrl = normalizeProfileImageUrl(
                identity.profileImageUrl()
        );

        Optional<AppUser> existingBySubject =
                appUserRepository.findByGoogleSubject(googleSubject);

        Optional<AppUser> existingByEmail =
                appUserRepository.findByEmailIgnoreCase(email);

        // Never silently link two different Google identities by email.
        if (existingByEmail.isPresent()
                && (existingBySubject.isEmpty()
                || !existingByEmail.get().getGoogleSubject()
                        .equals(googleSubject))) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This email is already associated with another account."
            );
        }

        AppUser user = existingBySubject.orElseGet(AppUser::new);

        user.setGoogleSubject(googleSubject);
        user.setEmail(email);
        user.setFullName(fullName);
        user.setProfileImageUrl(profileImageUrl);

        return appUserRepository.save(user);
    }

    private String normalizeRequired(
            String value,
            String fieldName,
            int maximumLength
    ) {
        if (!StringUtils.hasText(value)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required."
            );
        }

        String normalized = value.trim();

        if (normalized.length() > maximumLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " exceeds the allowed length."
            );
        }

        return normalized;
    }

    private String normalizeProfileImageUrl(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }

        String normalized = value.trim();

        try {
            URI uri = URI.create(normalized);

            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || !StringUtils.hasText(uri.getHost())) {
                throw new IllegalArgumentException(
                        "Profile image URL must use HTTPS."
                );
            }

            return uri.toASCIIString();

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Profile image URL is invalid."
            );
        }
    }
}

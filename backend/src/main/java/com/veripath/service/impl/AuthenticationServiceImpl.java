package com.veripath.service.impl;

import com.veripath.dto.auth.VerifiedGoogleIdentity;
import com.veripath.entity.AppUser;
import com.veripath.security.GoogleTokenVerifier;
import com.veripath.service.AuthenticationService;
import com.veripath.service.UserService;

import org.springframework.stereotype.Service;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final GoogleTokenVerifier googleTokenVerifier;
    private final UserService userService;

    public AuthenticationServiceImpl(
            GoogleTokenVerifier googleTokenVerifier,
            UserService userService
    ) {
        this.googleTokenVerifier = googleTokenVerifier;
        this.userService = userService;
    }

    @Override
    public AppUser authenticateWithGoogle(String idToken) {

        VerifiedGoogleIdentity identity =
                googleTokenVerifier.verify(idToken);

        return userService.registerOrUpdateVerifiedIdentity(identity);
    }
}
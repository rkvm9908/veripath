package com.veripath.service.impl;

import com.veripath.entity.AppUser;
import com.veripath.service.CurrentUserService;
import com.veripath.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CurrentUserServiceImpl implements CurrentUserService {

    private final UserService userService;

    public CurrentUserServiceImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public AppUser getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw unauthorized();
        }

        /*
         * The authentication implementation must use the verified Google
         * subject (sub) as Authentication.getName().
         */
        String googleSubject = authentication.getName();

        if (!StringUtils.hasText(googleSubject)) {
            throw unauthorized();
        }

        return userService.findByGoogleSubject(googleSubject)
                .orElseThrow(this::unauthorized);
    }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Authentication is required."
        );
    }
}
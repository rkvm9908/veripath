package com.veripath.service.impl;

import com.veripath.entity.AppUser;
import com.veripath.repository.AppUserRepository;
import com.veripath.service.CurrentUserService;
import com.veripath.service.UserProfileService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final CurrentUserService currentUserService;
    private final AppUserRepository appUserRepository;

    public UserProfileServiceImpl(
            CurrentUserService currentUserService,
            AppUserRepository appUserRepository
    ) {
        this.currentUserService = currentUserService;
        this.appUserRepository = appUserRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AppUser getCurrentProfile() {
        return currentUserService.getCurrentUser();
    }

    @Override
    @Transactional
    public AppUser updateCurrentProfile(String fullName) {

        if (!StringUtils.hasText(fullName)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name is required."
            );
        }

        String normalizedName = fullName.trim();

        if (normalizedName.length() > 150) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name must not exceed 150 characters."
            );
        }

        AppUser currentUser = currentUserService.getCurrentUser();

        // Only the editable profile field is updated.
        // Google subject, email and profile image remain unchanged.
        currentUser.setFullName(normalizedName);

        return appUserRepository.save(currentUser);
    }
}
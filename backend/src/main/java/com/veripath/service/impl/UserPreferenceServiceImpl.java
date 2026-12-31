package com.veripath.service.impl;

import com.veripath.entity.AppUser;
import com.veripath.entity.UserPreference;
import com.veripath.entity.enums.ThemePreference;
import com.veripath.repository.UserPreferenceRepository;
import com.veripath.service.CurrentUserService;
import com.veripath.service.UserPreferenceService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserPreferenceServiceImpl implements UserPreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;
    private final CurrentUserService currentUserService;

    public UserPreferenceServiceImpl(
            UserPreferenceRepository userPreferenceRepository,
            CurrentUserService currentUserService) {

        this.userPreferenceRepository = userPreferenceRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional(readOnly = true)
    public ThemePreference getCurrentTheme() {

        AppUser currentUser = currentUserService.getCurrentUser();

        UUID userId = currentUser.getId();

        return userPreferenceRepository.findByUser_Id(userId)
                .map(UserPreference::getTheme)
                .orElse(ThemePreference.SYSTEM);
    }

    @Override
    @Transactional
    public ThemePreference updateCurrentTheme(ThemePreference theme) {

        if (theme == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Theme preference is required."
            );
        }

        AppUser currentUser = currentUserService.getCurrentUser();

        UUID userId = currentUser.getId();

        Optional<UserPreference> existingPreference =
                userPreferenceRepository.findByUser_Id(userId);

        UserPreference preference = existingPreference
                .orElseGet(UserPreference::new);

        preference.setUser(currentUser);
        preference.setTheme(theme);

        userPreferenceRepository.save(preference);

        return theme;
    }
}
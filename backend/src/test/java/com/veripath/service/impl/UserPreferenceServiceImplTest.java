package com.veripath.service.impl;

import com.veripath.entity.AppUser;
import com.veripath.entity.UserPreference;
import com.veripath.entity.enums.ThemePreference;
import com.veripath.repository.UserPreferenceRepository;
import com.veripath.service.CurrentUserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserPreferenceServiceImplTest {

    @Mock
    private UserPreferenceRepository userPreferenceRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private UserPreferenceServiceImpl userPreferenceService;

    private AppUser mockCurrentUser() {

        AppUser user = mock(AppUser.class);

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(user.getId()).thenReturn(UUID.randomUUID());

        return user;
    }

    @Test
    void getCurrentThemeReturnsSystemWhenPreferenceDoesNotExist() {

        AppUser user = mockCurrentUser();

        when(userPreferenceRepository.findByUser_Id(user.getId()))
                .thenReturn(Optional.empty());

        ThemePreference result =
                userPreferenceService.getCurrentTheme();

        assertEquals(ThemePreference.SYSTEM, result);

        verify(userPreferenceRepository)
                .findByUser_Id(user.getId());

        verify(userPreferenceRepository, never())
                .save(any(UserPreference.class));
    }

    @Test
    void getCurrentThemeReturnsSavedTheme() {

        AppUser user = mockCurrentUser();

        UserPreference preference = new UserPreference();
        preference.setUser(user);
        preference.setTheme(ThemePreference.DARK);

        when(userPreferenceRepository.findByUser_Id(user.getId()))
                .thenReturn(Optional.of(preference));

        ThemePreference result =
                userPreferenceService.getCurrentTheme();

        assertEquals(ThemePreference.DARK, result);

        verify(userPreferenceRepository, never())
                .save(any(UserPreference.class));
    }

    @Test
    void updateCurrentThemeCreatesNewPreferenceWhenMissing() {

        AppUser user = mockCurrentUser();

        when(userPreferenceRepository.findByUser_Id(user.getId()))
                .thenReturn(Optional.empty());

        ThemePreference result =
                userPreferenceService.updateCurrentTheme(
                        ThemePreference.DARK
                );

        ArgumentCaptor<UserPreference> captor =
                ArgumentCaptor.forClass(UserPreference.class);

        verify(userPreferenceRepository).save(captor.capture());

        UserPreference savedPreference = captor.getValue();

        assertEquals(ThemePreference.DARK, result);
        assertEquals(ThemePreference.DARK, savedPreference.getTheme());
        assertSame(user, savedPreference.getUser());
    }

    @Test
    void updateCurrentThemeUpdatesExistingPreference() {

        AppUser user = mockCurrentUser();

        UserPreference existingPreference = new UserPreference();
        existingPreference.setUser(user);
        existingPreference.setTheme(ThemePreference.SYSTEM);

        when(userPreferenceRepository.findByUser_Id(user.getId()))
                .thenReturn(Optional.of(existingPreference));

        ThemePreference result =
                userPreferenceService.updateCurrentTheme(
                        ThemePreference.LIGHT
                );

        assertEquals(ThemePreference.LIGHT, result);
        assertEquals(
                ThemePreference.LIGHT,
                existingPreference.getTheme()
        );

        verify(userPreferenceRepository)
                .save(existingPreference);
    }

    @Test
    void updateCurrentThemeRejectsNullTheme() {

        assertThrows(
                ResponseStatusException.class,
                () -> userPreferenceService.updateCurrentTheme(null)
        );

        verifyNoInteractions(
                currentUserService,
                userPreferenceRepository
        );
    }
}
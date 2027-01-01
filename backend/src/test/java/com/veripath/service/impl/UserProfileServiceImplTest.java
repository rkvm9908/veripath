package com.veripath.service.impl;

import com.veripath.entity.AppUser;
import com.veripath.repository.AppUserRepository;
import com.veripath.service.CurrentUserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceImplTest {

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private UserProfileServiceImpl userProfileService;

    @Test
    void shouldReturnCurrentProfile() {

        AppUser user = new AppUser();
        user.setFullName("Test User");

        when(currentUserService.getCurrentUser()).thenReturn(user);

        AppUser result = userProfileService.getCurrentProfile();

        assertSame(user, result);
        assertEquals("Test User", result.getFullName());

        verify(currentUserService).getCurrentUser();
        verifyNoInteractions(appUserRepository);
    }

    @Test
    void shouldUpdateOnlyFullName() {

        AppUser user = new AppUser();
        user.setGoogleSubject("google-sub-123");
        user.setEmail("test@example.com");
        user.setFullName("Old Name");
        user.setProfileImageUrl("https://example.com/avatar.png");

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(appUserRepository.save(user)).thenReturn(user);

        AppUser result = userProfileService.updateCurrentProfile("  New Name  ");

        assertEquals("New Name", result.getFullName());
        assertEquals("google-sub-123", result.getGoogleSubject());
        assertEquals("test@example.com", result.getEmail());
        assertEquals(
                "https://example.com/avatar.png",
                result.getProfileImageUrl()
        );

        verify(appUserRepository).save(user);
    }

    @Test
    void shouldRejectBlankFullName() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userProfileService.updateCurrentProfile("   ")
        );

        assertEquals(
                HttpStatus.BAD_REQUEST.value(),
                exception.getStatusCode().value()
        );

        verifyNoInteractions(currentUserService, appUserRepository);
    }

    @Test
    void shouldRejectFullNameExceeding150Characters() {

        String longName = "A".repeat(151);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userProfileService.updateCurrentProfile(longName)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST.value(),
                exception.getStatusCode().value()
        );

        verifyNoInteractions(currentUserService, appUserRepository);
    }
}
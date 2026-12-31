package com.veripath.service.impl;

import com.veripath.dto.auth.VerifiedGoogleIdentity;
import com.veripath.entity.AppUser;
import com.veripath.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldCreateNewUserFromVerifiedIdentity() {
        VerifiedGoogleIdentity identity = new VerifiedGoogleIdentity(
                "google-sub-123",
                "  TEST@example.com ",
                " Test User ",
                "https://example.com/avatar.png"
        );

        when(appUserRepository.findByGoogleSubject("google-sub-123"))
                .thenReturn(Optional.empty());

        when(appUserRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.empty());

        when(appUserRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppUser result =
                userService.registerOrUpdateVerifiedIdentity(identity);

        assertEquals("google-sub-123", result.getGoogleSubject());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("Test User", result.getFullName());
        assertEquals(
                "https://example.com/avatar.png",
                result.getProfileImageUrl()
        );

        verify(appUserRepository).save(any(AppUser.class));
    }

    @Test
    void shouldUpdateExistingUserWithSameGoogleSubject() {
        AppUser existingUser = new AppUser();
        existingUser.setGoogleSubject("google-sub-123");
        existingUser.setEmail("old@example.com");
        existingUser.setFullName("Old Name");

        VerifiedGoogleIdentity identity = new VerifiedGoogleIdentity(
                "google-sub-123",
                "new@example.com",
                "Updated Name",
                null
        );

        when(appUserRepository.findByGoogleSubject("google-sub-123"))
                .thenReturn(Optional.of(existingUser));

        when(appUserRepository.findByEmailIgnoreCase("new@example.com"))
                .thenReturn(Optional.empty());

        when(appUserRepository.save(existingUser))
                .thenReturn(existingUser);

        AppUser result =
                userService.registerOrUpdateVerifiedIdentity(identity);

        assertSame(existingUser, result);
        assertEquals("new@example.com", result.getEmail());
        assertEquals("Updated Name", result.getFullName());
        assertNull(result.getProfileImageUrl());

        verify(appUserRepository).save(existingUser);
    }

    @Test
    void shouldRejectEmailAlreadyOwnedByAnotherGoogleAccount() {
        AppUser anotherUser = new AppUser();
        anotherUser.setGoogleSubject("different-google-sub");

        VerifiedGoogleIdentity identity = new VerifiedGoogleIdentity(
                "google-sub-123",
                "existing@example.com",
                "Test User",
                null
        );

        when(appUserRepository.findByGoogleSubject("google-sub-123"))
                .thenReturn(Optional.empty());

        when(appUserRepository.findByEmailIgnoreCase("existing@example.com"))
                .thenReturn(Optional.of(anotherUser));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerOrUpdateVerifiedIdentity(identity)
        );

        assertEquals(409, exception.getStatusCode().value());
        verify(appUserRepository, never()).save(any(AppUser.class));
    }

    @Test
    void shouldRejectNonHttpsProfileImageUrl() {
        VerifiedGoogleIdentity identity = new VerifiedGoogleIdentity(
                "google-sub-123",
                "test@example.com",
                "Test User",
                "http://example.com/avatar.png"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerOrUpdateVerifiedIdentity(identity)
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(appUserRepository, never()).save(any(AppUser.class));
    }
}

package com.veripath.service.impl;

import com.veripath.dto.auth.VerifiedGoogleIdentity;
import com.veripath.entity.AppUser;
import com.veripath.repository.AppUserRepository;
import com.veripath.security.TesterAccessPolicy;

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

    @Mock
    private TesterAccessPolicy testerAccessPolicy;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldCreateNewUserFromApprovedVerifiedIdentity() {
        VerifiedGoogleIdentity identity = new VerifiedGoogleIdentity(
                "google-sub-123",
                "  TEST@example.com ",
                " Test User ",
                "https://example.com/avatar.png"
        );

        when(testerAccessPolicy.isAllowed("test@example.com"))
                .thenReturn(true);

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

        verify(testerAccessPolicy).isAllowed("test@example.com");
        verify(appUserRepository).save(any(AppUser.class));
    }

    @Test
    void shouldUpdateExistingApprovedUser() {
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

        when(testerAccessPolicy.isAllowed("new@example.com"))
                .thenReturn(true);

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

        verify(testerAccessPolicy).isAllowed("new@example.com");
        verify(appUserRepository).save(existingUser);
    }

    @Test
    void shouldRejectUnapprovedNewUserBeforeDatabaseAccess() {
        VerifiedGoogleIdentity identity = new VerifiedGoogleIdentity(
                "google-sub-new",
                "outsider@example.com",
                "Unknown User",
                null
        );

        when(testerAccessPolicy.isAllowed("outsider@example.com"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerOrUpdateVerifiedIdentity(identity)
        );

        assertEquals(403, exception.getStatusCode().value());

        verify(testerAccessPolicy).isAllowed("outsider@example.com");
        verifyNoInteractions(appUserRepository);
    }

    @Test
    void shouldRejectPreviouslyRegisteredUserWhenRemovedFromAllowlist() {
        VerifiedGoogleIdentity identity = new VerifiedGoogleIdentity(
                "google-sub-existing",
                "removed@example.com",
                "Existing User",
                null
        );

        when(testerAccessPolicy.isAllowed("removed@example.com"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerOrUpdateVerifiedIdentity(identity)
        );

        assertEquals(403, exception.getStatusCode().value());
        verifyNoInteractions(appUserRepository);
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

        when(testerAccessPolicy.isAllowed("existing@example.com"))
                .thenReturn(true);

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

        when(testerAccessPolicy.isAllowed("test@example.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerOrUpdateVerifiedIdentity(identity)
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(appUserRepository, never()).save(any(AppUser.class));
    }
}

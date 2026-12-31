package com.veripath.service.impl;

import com.veripath.entity.AppUser;
import com.veripath.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CurrentUserServiceImplTest {

    private final UserService userService = mock(UserService.class);

    private final CurrentUserServiceImpl currentUserService =
            new CurrentUserServiceImpl(userService);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnAuthenticatedApplicationUser() {
        AppUser expectedUser = new AppUser();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "google-sub-123",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );

        when(userService.findByGoogleSubject("google-sub-123"))
                .thenReturn(Optional.of(expectedUser));

        AppUser result = currentUserService.getCurrentUser();

        assertSame(expectedUser, result);
        verify(userService).findByGoogleSubject("google-sub-123");
    }

    @Test
    void shouldRejectMissingAuthentication() {
        SecurityContextHolder.clearContext();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> currentUserService.getCurrentUser()
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                exception.getStatusCode().value()
        );

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectAnonymousAuthentication() {
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken(
                        "test-key",
                        "anonymousUser",
                        List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))
                )
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> currentUserService.getCurrentUser()
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                exception.getStatusCode().value()
        );

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectAuthenticatedSubjectWithoutLocalUser() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "unknown-google-sub",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );

        when(userService.findByGoogleSubject("unknown-google-sub"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> currentUserService.getCurrentUser()
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                exception.getStatusCode().value()
        );
    }
}
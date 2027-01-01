package com.veripath.controller;

import com.veripath.dto.auth.GoogleLoginRequest;
import com.veripath.entity.AppUser;
import com.veripath.service.AuthenticationService;
import com.veripath.service.CurrentUserService;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private SecurityContextRepository securityContextRepository;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private AuthController controller() {
        return new AuthController(
                authenticationService,
                currentUserService,
                securityContextRepository,
                false,
                "Lax"
        );
    }

    @Test
    void shouldCreateAuthenticatedSessionAfterGoogleLogin() {

        AppUser user = new AppUser();
        user.setGoogleSubject("google-sub-123");
        user.setEmail("user@example.com");
        user.setFullName("Example User");

        when(authenticationService.authenticateWithGoogle("valid-token"))
                .thenReturn(user);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.setMethod("POST");
        request.getSession(true);

        var result = controller().loginWithGoogle(
                new GoogleLoginRequest("valid-token"),
                request,
                response
        );

        assertEquals(200, result.getStatusCode().value());
        assertTrue(result.getBody().success());
        assertEquals("user@example.com", result.getBody().data().email());
        assertEquals(
                "google-sub-123",
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName()
        );

        verify(securityContextRepository).saveContext(
                any(),
                eq(request),
                eq(response)
        );
    }

    @Test
    void shouldInvalidateSessionOnLogout() {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.getSession(true);

        var result = controller().logout(request, response);

        assertEquals(204, result.getStatusCode().value());
        assertNull(request.getSession(false));
        assertNotNull(response.getHeader("Set-Cookie"));
        assertTrue(response.getHeader("Set-Cookie").contains("Max-Age=0"));
    }

    @Test
    void shouldReturnCurrentAuthenticatedUser() {

        AppUser user = new AppUser();
        user.setGoogleSubject("google-sub-123");
        user.setEmail("user@example.com");
        user.setFullName("Example User");

        when(currentUserService.getCurrentUser())
                .thenReturn(user);

        var result = controller().getCurrentUser();

        assertEquals(200, result.getStatusCode().value());
        assertEquals("user@example.com", result.getBody().data().email());
    }
}
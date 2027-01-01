package com.veripath.controller;

import com.veripath.dto.ApiSuccessResponse;
import com.veripath.dto.auth.AuthUserResponse;
import com.veripath.dto.auth.GoogleLoginRequest;
import com.veripath.dto.auth.GoogleLoginResponse;
import com.veripath.entity.AppUser;
import com.veripath.service.AuthenticationService;
import com.veripath.service.CurrentUserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationService authenticationService;
    private final CurrentUserService currentUserService;
    private final SecurityContextRepository securityContextRepository;
    private final boolean secureCookie;
    private final String sameSite;

    private final SecurityContextLogoutHandler logoutHandler =
            new SecurityContextLogoutHandler();

    public AuthController(
            AuthenticationService authenticationService,
            CurrentUserService currentUserService,
            SecurityContextRepository securityContextRepository,
            @Value("${server.servlet.session.cookie.secure:false}")
            boolean secureCookie,
            @Value("${server.servlet.session.cookie.same-site:Lax}")
            String sameSite
    ) {
        this.authenticationService = authenticationService;
        this.currentUserService = currentUserService;
        this.securityContextRepository = securityContextRepository;
        this.secureCookie = secureCookie;
        this.sameSite = sameSite;
    }

    @PostMapping("/google")
    public ResponseEntity<GoogleLoginResponse> loginWithGoogle(
            @Valid @RequestBody GoogleLoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
    ) {

        AppUser user = authenticationService.authenticateWithGoogle(
                request.idToken()
        );

        // Rotate an existing session ID to prevent session fixation.
        if (servletRequest.getSession(false) != null) {
            servletRequest.changeSessionId();
        }

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        user.getGoogleSubject(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // Explicitly persist the authenticated context in the HTTP session.
        securityContextRepository.saveContext(
                context,
                servletRequest,
                servletResponse
        );

        GoogleLoginResponse response = new GoogleLoginResponse(
                true,
                AuthUserResponse.from(user),
                "Authentication successful"
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<AuthUserResponse>> getCurrentUser() {

        AppUser user = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                ApiSuccessResponse.of(AuthUserResponse.from(user))
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        logoutHandler.logout(request, response, authentication);

        ResponseCookie expiredSessionCookie =
                ResponseCookie.from("JSESSIONID", "")
                        .httpOnly(true)
                        .secure(secureCookie)
                        .sameSite(sameSite)
                        .path("/")
                        .maxAge(Duration.ZERO)
                        .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                expiredSessionCookie.toString()
        );

        return ResponseEntity.noContent().build();
    }
}
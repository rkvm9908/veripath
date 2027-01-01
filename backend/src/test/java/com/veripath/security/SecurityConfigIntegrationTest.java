package com.veripath.security;

import com.veripath.config.SecurityConfig;
import com.veripath.controller.CsrfController;
import com.veripath.controller.UserPreferenceController;
import com.veripath.entity.enums.ThemePreference;
import com.veripath.service.UserPreferenceService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.when;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        UserPreferenceController.class,
        CsrfController.class
})
@Import(SecurityConfig.class)
class SecurityConfigIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CsrfTokenRepository csrfTokenRepository;

    @MockitoBean
    private UserPreferenceService userPreferenceService;

    @Test
    void shouldUseCookieCsrfTokenRepository() {
        assertInstanceOf(
                CookieCsrfTokenRepository.class,
                csrfTokenRepository
        );
    }

    @Test
    void unauthenticatedRequestShouldReturn401() throws Exception {

        mockMvc.perform(get("/api/v1/users/me/preferences"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void authenticatedRequestWithoutCsrfShouldReturn403() throws Exception {

        mockMvc.perform(put("/api/v1/users/me/preferences")
                        .with(user("google-subject"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "theme": "DARK"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void authenticatedRequestWithValidCsrfShouldBeAllowed() throws Exception {

        when(userPreferenceService.updateCurrentTheme(ThemePreference.DARK))
                .thenReturn(ThemePreference.DARK);

        mockMvc.perform(put("/api/v1/users/me/preferences")
                        .with(user("google-subject"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "theme": "DARK"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.theme").value("DARK"));
    }

    @Test
    void authenticatedGetRequestShouldBeAllowed() throws Exception {

        when(userPreferenceService.getCurrentTheme())
                .thenReturn(ThemePreference.SYSTEM);

        mockMvc.perform(get("/api/v1/users/me/preferences")
                        .with(user("google-subject")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.theme").value("SYSTEM"));
    }

    @Test
    void csrfEndpointShouldReturnTokenAndCookie() throws Exception {

        mockMvc.perform(get("/api/v1/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
                .andExpect(jsonPath("$.parameterName").value("_csrf"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(header().exists("Set-Cookie"))
                .andExpect(header().string(
                        "Set-Cookie",
                        org.hamcrest.Matchers.containsString("XSRF-TOKEN")
                ));
    }

    @Test
    void allowedCorsOriginShouldBeAccepted() throws Exception {

        mockMvc.perform(options("/api/v1/users/me/preferences")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "PUT")
                        .header(
                                "Access-Control-Request-Headers",
                                "content-type,x-xsrf-token"
                        ))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "http://localhost:4200"
                ))
                .andExpect(header().string(
                        "Access-Control-Allow-Credentials",
                        "true"
                ));
    }

    @Test
    void disallowedCorsOriginShouldBeRejected() throws Exception {

        mockMvc.perform(options("/api/v1/users/me/preferences")
                        .header("Origin", "https://untrusted.example")
                        .header("Access-Control-Request-Method", "PUT"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(
                        "Access-Control-Allow-Origin"
                ));
    }
}
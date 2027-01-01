package com.veripath.controller;

import com.veripath.entity.AppUser;
import com.veripath.exception.GlobalExceptionHandler;
import com.veripath.service.UserProfileService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserProfileControllerTest {

    @Mock
    private UserProfileService userProfileService;

    private MockMvc mockMvc;

    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new UserProfileController(userProfileService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void getProfileReturnsCurrentUserProfile() throws Exception {

        AppUser user = new AppUser();
        user.setEmail("test@example.com");
        user.setFullName("Test User");
        user.setProfileImageUrl("https://example.com/avatar.png");

        when(userProfileService.getCurrentProfile()).thenReturn(user);

        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("test@example.com"))
                .andExpect(jsonPath("$.data.fullName").value("Test User"))
                .andExpect(jsonPath("$.data.profileImageUrl")
                        .value("https://example.com/avatar.png"));

        verify(userProfileService).getCurrentProfile();
    }

    @Test
    void updateProfileReturnsUpdatedProfile() throws Exception {

        AppUser user = new AppUser();
        user.setEmail("test@example.com");
        user.setFullName("Updated Name");

        when(userProfileService.updateCurrentProfile("Updated Name"))
                .thenReturn(user);

        mockMvc.perform(patch("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Updated Name"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.fullName").value("Updated Name"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"));

        verify(userProfileService).updateCurrentProfile("Updated Name");
    }

    @Test
    void updateProfileRejectsBlankName() throws Exception {

        mockMvc.perform(patch("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userProfileService);
    }

    @Test
    void updateProfileRejectsMissingName() throws Exception {

        mockMvc.perform(patch("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userProfileService);
    }
}
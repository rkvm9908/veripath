package com.veripath.controller;

import com.veripath.dto.ApiSuccessResponse;
import com.veripath.dto.preferences.ThemePreferenceResponse;
import com.veripath.dto.preferences.UpdateThemePreferenceRequest;
import com.veripath.service.UserPreferenceService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me/preferences")
public class UserPreferenceController {

    private final UserPreferenceService userPreferenceService;

    public UserPreferenceController(UserPreferenceService userPreferenceService) {
        this.userPreferenceService = userPreferenceService;
    }

    @GetMapping
    public ResponseEntity<ApiSuccessResponse<ThemePreferenceResponse>> getCurrentPreferences() {
        ThemePreferenceResponse response =
                new ThemePreferenceResponse(userPreferenceService.getCurrentTheme());

        return ResponseEntity.ok(ApiSuccessResponse.of(response));
    }

    @PutMapping
    public ResponseEntity<ApiSuccessResponse<ThemePreferenceResponse>> updatePreferences(
            @Valid @RequestBody UpdateThemePreferenceRequest request) {

        ThemePreferenceResponse response = new ThemePreferenceResponse(
                userPreferenceService.updateCurrentTheme(request.theme())
        );

        return ResponseEntity.ok(ApiSuccessResponse.of(response));
    }
}
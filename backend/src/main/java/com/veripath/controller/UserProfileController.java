package com.veripath.controller;

import com.veripath.dto.ApiSuccessResponse;
import com.veripath.dto.auth.AuthUserResponse;
import com.veripath.dto.profile.UpdateProfileRequest;
import com.veripath.entity.AppUser;
import com.veripath.service.UserProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping
    public ResponseEntity<ApiSuccessResponse<AuthUserResponse>> getProfile() {

        AppUser user = userProfileService.getCurrentProfile();

        return ResponseEntity.ok(
                ApiSuccessResponse.of(AuthUserResponse.from(user))
        );
    }

    @PatchMapping
    public ResponseEntity<ApiSuccessResponse<AuthUserResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request
    ) {

        AppUser updatedUser = userProfileService.updateCurrentProfile(
                request.fullName()
        );

        return ResponseEntity.ok(
                ApiSuccessResponse.of(AuthUserResponse.from(updatedUser))
        );
    }
}
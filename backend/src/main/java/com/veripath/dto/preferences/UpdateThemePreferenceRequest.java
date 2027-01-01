package com.veripath.dto.preferences;

import com.veripath.entity.enums.ThemePreference;
import jakarta.validation.constraints.NotNull;

public record UpdateThemePreferenceRequest(
        @NotNull(message = "Theme is required.")
        ThemePreference theme
) {
}
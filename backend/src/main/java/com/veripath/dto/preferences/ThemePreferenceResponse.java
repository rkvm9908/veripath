package com.veripath.dto.preferences;

import com.veripath.entity.enums.ThemePreference;

public record ThemePreferenceResponse(
        ThemePreference theme
) {
}
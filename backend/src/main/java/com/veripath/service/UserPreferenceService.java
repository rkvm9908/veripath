package com.veripath.service;

import com.veripath.entity.enums.ThemePreference;

public interface UserPreferenceService {

    ThemePreference getCurrentTheme();

    ThemePreference updateCurrentTheme(ThemePreference theme);
}
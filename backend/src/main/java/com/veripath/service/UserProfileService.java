package com.veripath.service;

import com.veripath.entity.AppUser;

public interface UserProfileService {

    AppUser getCurrentProfile();

    AppUser updateCurrentProfile(String fullName);
}
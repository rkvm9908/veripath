package com.veripath.service;

import com.veripath.dto.auth.VerifiedGoogleIdentity;
import com.veripath.entity.AppUser;

import java.util.Optional;

public interface UserService {

    Optional<AppUser> findByGoogleSubject(String googleSubject);

    AppUser registerOrUpdateVerifiedIdentity(
            VerifiedGoogleIdentity identity
    );
}
package com.veripath.service;

import com.veripath.entity.AppUser;

public interface AuthenticationService {

    AppUser authenticateWithGoogle(String idToken);
}
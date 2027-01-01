package com.veripath.security;

import com.veripath.dto.auth.VerifiedGoogleIdentity;

public interface GoogleTokenVerifier {

    VerifiedGoogleIdentity verify(String idToken);
}
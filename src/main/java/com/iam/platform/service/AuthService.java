package com.iam.platform.service;

import com.iam.platform.dto.AuthResponse;
import com.iam.platform.dto.LoginRequest;
import com.iam.platform.dto.MfaSetupResponse;
import com.iam.platform.dto.MfaVerifyRequest;
import com.iam.platform.dto.RefreshTokenRequest;
import com.iam.platform.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse verifyMfa(MfaVerifyRequest request);

    AuthResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);

    MfaSetupResponse setupMfa(String username);
}

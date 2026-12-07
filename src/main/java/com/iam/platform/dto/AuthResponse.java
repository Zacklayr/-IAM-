package com.iam.platform.dto;

public class AuthResponse {

    private String message;
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private boolean mfaRequired;

    public AuthResponse() {
    }

    public AuthResponse(
            String message,
            String accessToken,
            String refreshToken,
            String tokenType,
            boolean mfaRequired
    ) {
        this.message = message;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = tokenType;
        this.mfaRequired = mfaRequired;
    }

    public String getMessage() {
        return message;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public boolean isMfaRequired() {
        return mfaRequired;
    }
}
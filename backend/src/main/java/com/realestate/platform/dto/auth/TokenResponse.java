package com.realestate.platform.dto.auth;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        String username
) {
    public TokenResponse(String accessToken, String refreshToken, String username) {
        this(accessToken, refreshToken, "Bearer", username);
    }
}

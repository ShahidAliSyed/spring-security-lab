package com.shad.refresh_token_security.application.auth;

import jakarta.validation.constraints.NotBlank;

public record ExpiredAccessTokenRefreshRequest(
        @NotBlank(message = "must not be blank")
        String expiredAccessToken,
        @NotBlank(message = "must not be blank")
        String refreshToken
) {
}

package com.shad.refresh_token_security.application.auth;

import java.time.Instant;

public record TokenPairResponse(
        String accessToken,
        long accessTokenExpiresInSeconds,
        Instant accessTokenExpiresAt,
        String refreshToken,
        long refreshTokenExpiresInSeconds,
        Instant refreshTokenExpiresAt,
        String refreshTokenId,
        String tokenType,
        Instant issuedAt
) {
}

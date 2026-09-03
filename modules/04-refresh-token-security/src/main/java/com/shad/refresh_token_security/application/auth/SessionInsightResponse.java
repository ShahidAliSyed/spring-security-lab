package com.shad.refresh_token_security.application.auth;

import java.time.Instant;

public record SessionInsightResponse(
        String email,
        String fullName,
        String role,
        String scenario,
        Instant accessTokenIssuedAt,
        Instant accessTokenExpiresAt,
        Instant refreshTokenExpiresAt,
        String nextAction
) {
}

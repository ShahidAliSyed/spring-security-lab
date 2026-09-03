package com.shad.refresh_token_security.application.auth;

import jakarta.validation.constraints.NotBlank;

public record AccessTokenStatusResponse(
        boolean expired,
        String message,
        String recommendedAction,
        @NotBlank String path
) {
}

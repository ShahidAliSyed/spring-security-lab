package com.shad.refresh_token_security.application.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Email(message = "must be a valid email address")
        @NotBlank(message = "must not be blank")
        String email,
        @NotBlank(message = "must not be blank")
        String password
) {
}

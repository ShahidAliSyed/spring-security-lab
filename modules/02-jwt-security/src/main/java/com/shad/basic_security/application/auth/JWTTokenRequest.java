package com.shad.basic_security.application.auth;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record JWTTokenRequest(@NotBlank @Email String email, @NotBlank String password) {
}
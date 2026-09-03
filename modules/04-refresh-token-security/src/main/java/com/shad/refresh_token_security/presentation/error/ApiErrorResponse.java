package com.shad.refresh_token_security.presentation.error;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
    public static ApiErrorResponse of(HttpStatus status, String message, HttpServletRequest request) {
        return new ApiErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), message, request.getRequestURI(), List.of());
    }

    public static ApiErrorResponse of(HttpStatus status, String message, HttpServletRequest request, List<String> details) {
        return new ApiErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), message, request.getRequestURI(), details);
    }
}

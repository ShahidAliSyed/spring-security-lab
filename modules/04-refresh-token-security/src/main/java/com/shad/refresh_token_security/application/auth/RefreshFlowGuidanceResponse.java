package com.shad.refresh_token_security.application.auth;

public record RefreshFlowGuidanceResponse(
        String message,
        String nextEndpoint,
        String reason
) {
}

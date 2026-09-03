package com.shad.refresh_token_security.presentation.rest;

import com.shad.refresh_token_security.application.auth.ExpiredAccessTokenRefreshRequest;
import com.shad.refresh_token_security.application.auth.LoginRequest;
import com.shad.refresh_token_security.application.auth.RefreshFlowGuidanceResponse;
import com.shad.refresh_token_security.application.auth.RefreshTokenApplicationService;
import com.shad.refresh_token_security.application.auth.RefreshTokenRequest;
import com.shad.refresh_token_security.application.auth.SessionInsightRequest;
import com.shad.refresh_token_security.application.auth.SessionInsightResponse;
import com.shad.refresh_token_security.application.auth.TokenPairResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class RefreshTokenAuthController {

    private final RefreshTokenApplicationService refreshTokenApplicationService;

    public RefreshTokenAuthController(RefreshTokenApplicationService refreshTokenApplicationService) {
        this.refreshTokenApplicationService = refreshTokenApplicationService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenPairResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(refreshTokenApplicationService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenPairResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(refreshTokenApplicationService.refresh(request));
    }

    @PostMapping("/session")
    public ResponseEntity<SessionInsightResponse> session(@RequestHeader("Authorization") String authorizationHeader,
                                                          @Valid @RequestBody SessionInsightRequest request,
                                                          Authentication authentication) {
        if (!authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization header must use the Bearer scheme.");
        }

        String accessToken = authorizationHeader.substring(7);
        SessionInsightResponse session = refreshTokenApplicationService.currentSession(
                accessToken,
                refreshTokenApplicationService.extractRefreshTokenExpiration(request.refreshToken())
        );

        return ResponseEntity.ok(new SessionInsightResponse(
                authentication.getName(),
                session.fullName(),
                session.role(),
                session.scenario(),
                session.accessTokenIssuedAt(),
                session.accessTokenExpiresAt(),
                session.refreshTokenExpiresAt(),
                session.nextAction()
        ));
    }

    @PostMapping("/refresh-guidance")
    public ResponseEntity<RefreshFlowGuidanceResponse> refreshGuidance(@Valid @RequestBody ExpiredAccessTokenRefreshRequest request) {
        refreshTokenApplicationService.ensureExpiredAccessTokenCanBeRefreshed(request.expiredAccessToken(), request.refreshToken());
        return ResponseEntity.ok(new RefreshFlowGuidanceResponse(
                "The access token is expired, and the refresh token is still valid for session renewal.",
                "/api/auth/refresh",
                "Use the stored refresh token to obtain a new access token before retrying the protected banking API."
        ));
    }
}

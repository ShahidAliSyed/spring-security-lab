package com.shad.refresh_token_security.application.auth;

import com.shad.refresh_token_security.domain.model.RefreshTokenRecord;
import com.shad.refresh_token_security.domain.model.Users;
import com.shad.refresh_token_security.infrastructure.persistence.AppUserRepository;
import com.shad.refresh_token_security.infrastructure.persistence.RefreshTokenRepository;
import com.shad.refresh_token_security.infrastructure.security.JwtTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RefreshTokenApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RefreshTokenApplicationService.class);
    private static final String SCENARIO = "Retail banking mobile app session renewal";

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenService jwtTokenService;

    public RefreshTokenApplicationService(AuthenticationManager authenticationManager,
                                          AppUserRepository appUserRepository,
                                          RefreshTokenRepository refreshTokenRepository,
                                          JwtTokenService jwtTokenService) {
        this.authenticationManager = authenticationManager;
        this.appUserRepository = appUserRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtTokenService = jwtTokenService;
    }

    @Transactional
    public TokenPairResponse login(LoginRequest request) {
        // Production-style login flow:
        // 1. authenticate credentials
        // 2. mint a short-lived access token for API authorization
        // 3. mint a long-lived refresh token with a unique token id (jti)
        // 4. persist refresh-token state so rotation and replay detection are possible
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        Users user = appUserRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        String refreshTokenId = jwtTokenService.newTokenId();
        String accessToken = jwtTokenService.createAccessToken(user);
        String refreshToken = jwtTokenService.createRefreshToken(user, refreshTokenId);

        RefreshTokenRecord tokenRecord = new RefreshTokenRecord();
        tokenRecord.setTokenId(refreshTokenId);
        tokenRecord.setUser(user);
        tokenRecord.setIssuedAt(jwtTokenService.extractIssuedAt(refreshToken));
        tokenRecord.setExpiresAt(jwtTokenService.extractExpiration(refreshToken));
        tokenRecord.setRevoked(false);
        refreshTokenRepository.save(tokenRecord);

        LOGGER.info("Issued access and refresh tokens for {} in scenario {} with refresh token id {}",
                user.getEmail(), SCENARIO, refreshTokenId);
        Instant issuedAt = Instant.now();
        return new TokenPairResponse(
                accessToken,
                jwtTokenService.getAccessTokenExpirationSeconds(),
                jwtTokenService.extractExpiration(accessToken),
                refreshToken,
                jwtTokenService.getRefreshTokenExpirationSeconds(),
                tokenRecord.getExpiresAt(),
                refreshTokenId,
                "Bearer",
                issuedAt
        );
    }

    @Transactional
    public TokenPairResponse refresh(RefreshTokenRequest request) {
        Claims claims;
        try {
            claims = jwtTokenService.parse(request.refreshToken());
        } catch (JwtException exception) {
            LOGGER.warn("Rejected malformed or tampered refresh token");
            throw new InvalidRefreshTokenException("Refresh token is invalid or malformed.");
        }

        if (!"refresh".equals(claims.get("token_use", String.class))) {
            LOGGER.warn("Rejected token on refresh endpoint because token_use was not refresh");
            throw new InvalidRefreshTokenException("Only refresh tokens can be used on this endpoint.");
        }

        String tokenId = claims.getId();
        Long userId = claims.get("user_id", Long.class);
        LOGGER.info("Processing refresh token rotation request for token id {}", tokenId);
        RefreshTokenRecord existingToken = refreshTokenRepository.findByTokenId(tokenId)
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token was not issued by this service."));

        if (!existingToken.getUser().getId().equals(userId)) {
            LOGGER.warn("Rejected refresh token {} because persisted user mapping did not match JWT user_id {}", tokenId, userId);
            throw new InvalidRefreshTokenException("Refresh token user mapping is invalid.");
        }

        if (existingToken.isRevoked()) {
            LOGGER.warn("Detected refresh token reuse for token id {} replaced by {}",
                    tokenId, existingToken.getReplacedByTokenId());
            throw new RefreshTokenReuseDetectedException(
                    "Refresh token reuse detected. Token was already rotated to " + existingToken.getReplacedByTokenId());
        }

        if (existingToken.getExpiresAt().isBefore(Instant.now())) {
            existingToken.setRevoked(true);
            refreshTokenRepository.save(existingToken);
            LOGGER.warn("Rejected expired refresh token id {}", tokenId);
            throw new InvalidRefreshTokenException("Refresh token has expired. Please sign in again.");
        }

        Users user = existingToken.getUser();
        String newRefreshTokenId = jwtTokenService.newTokenId();
        String newAccessToken = jwtTokenService.createAccessToken(user);
        String newRefreshToken = jwtTokenService.createRefreshToken(user, newRefreshTokenId);

        existingToken.setRevoked(true);
        existingToken.setReplacedByTokenId(newRefreshTokenId);

        RefreshTokenRecord replacementToken = new RefreshTokenRecord();
        replacementToken.setTokenId(newRefreshTokenId);
        replacementToken.setUser(user);
        replacementToken.setIssuedAt(jwtTokenService.extractIssuedAt(newRefreshToken));
        replacementToken.setExpiresAt(jwtTokenService.extractExpiration(newRefreshToken));
        replacementToken.setRevoked(false);

        refreshTokenRepository.save(existingToken);
        refreshTokenRepository.save(replacementToken);

        LOGGER.info("Rotated refresh token for {}. Previous token id {} replaced by {}", user.getEmail(), tokenId, newRefreshTokenId);
        Instant issuedAt = Instant.now();
        return new TokenPairResponse(
                newAccessToken,
                jwtTokenService.getAccessTokenExpirationSeconds(),
                jwtTokenService.extractExpiration(newAccessToken),
                newRefreshToken,
                jwtTokenService.getRefreshTokenExpirationSeconds(),
                replacementToken.getExpiresAt(),
                newRefreshTokenId,
                "Bearer",
                issuedAt
        );
    }

    public SessionInsightResponse currentSession(String accessToken, Instant refreshTokenExpiresAt) {
        Claims claims;
        try {
            claims = jwtTokenService.parse(accessToken);
        } catch (JwtException exception) {
            throw new InvalidRefreshTokenException("Access token is invalid or malformed.");
        }

        if (!"access".equals(claims.get("token_use", String.class))) {
            throw new InvalidRefreshTokenException("Access token is required for session insight.");
        }

        String email = claims.getSubject();
        LOGGER.debug("Building session insight for {}", email);
        Users user = appUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new InvalidRefreshTokenException("Authenticated user was not found."));

        return new SessionInsightResponse(
                user.getEmail(),
                user.getUsername(),
                user.getRole(),
                SCENARIO,
                jwtTokenService.extractIssuedAt(accessToken),
                jwtTokenService.extractExpiration(accessToken),
                refreshTokenExpiresAt,
                "When the access token expires, call POST /api/auth/refresh with the stored refresh token."
        );
    }

    public Instant extractRefreshTokenExpiration(String refreshToken) {
        try {
            Claims claims = jwtTokenService.parse(refreshToken);
            if (!"refresh".equals(claims.get("token_use", String.class))) {
                throw new InvalidRefreshTokenException("Only refresh tokens can be used for refresh lifecycle tracking.");
            }
            return claims.getExpiration().toInstant();
        } catch (JwtException exception) {
            throw new InvalidRefreshTokenException("Refresh token is invalid or malformed.");
        }
    }

    public void ensureExpiredAccessTokenCanBeRefreshed(String expiredAccessToken, String refreshToken) {
        try {
            jwtTokenService.parse(expiredAccessToken);
            throw new AccessDeniedException("Access token is still active. Use it to call the protected banking API.");
        } catch (io.jsonwebtoken.ExpiredJwtException exception) {
            LOGGER.info("Verified end-to-end scenario: expired access token can now be renewed using refresh token.");
            extractRefreshTokenExpiration(refreshToken);
        } catch (JwtException exception) {
            throw new InvalidRefreshTokenException("Access token is invalid or malformed.");
        }
    }
}

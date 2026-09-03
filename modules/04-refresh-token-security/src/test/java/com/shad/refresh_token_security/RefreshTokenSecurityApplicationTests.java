package com.shad.refresh_token_security;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RefreshTokenSecurityApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void loginReturnsAccessAndRefreshTokens() {
        ResponseEntity<String> response = restTemplate.postForEntity(
                url("/api/auth/login"),
                jsonRequest(Map.of("email", "admin@retailbank.local", "password", "admin123")),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(JsonPath.<String>read(response.getBody(), "$.accessToken")).isNotBlank();
        assertThat(JsonPath.<String>read(response.getBody(), "$.refreshToken")).isNotBlank();
        assertThat(JsonPath.<String>read(response.getBody(), "$.refreshTokenId")).isNotBlank();
        assertThat(JsonPath.<String>read(response.getBody(), "$.tokenType")).isEqualTo("Bearer");
    }

    @Test
    void refreshRotatesRefreshTokenAndReturnsNewPair() {
        ResponseEntity<String> loginResponse = restTemplate.postForEntity(
                url("/api/auth/login"),
                jsonRequest(Map.of("email", "admin@retailbank.local", "password", "admin123")),
                String.class
        );

        String originalRefreshToken = JsonPath.read(loginResponse.getBody(), "$.refreshToken");
        ResponseEntity<String> refreshResponse = restTemplate.postForEntity(
                url("/api/auth/refresh"),
                jsonRequest(Map.of("refreshToken", originalRefreshToken)),
                String.class
        );

        assertThat(refreshResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(JsonPath.<String>read(refreshResponse.getBody(), "$.refreshToken")).isNotEqualTo(originalRefreshToken);
        assertThat(JsonPath.<String>read(refreshResponse.getBody(), "$.accessToken")).isNotBlank();
    }

    @Test
    void reusingRotatedRefreshTokenReturnsUnauthorized() {
        ResponseEntity<String> loginResponse = restTemplate.postForEntity(
                url("/api/auth/login"),
                jsonRequest(Map.of("email", "admin@retailbank.local", "password", "admin123")),
                String.class
        );

        String refreshToken = JsonPath.read(loginResponse.getBody(), "$.refreshToken");
        restTemplate.postForEntity(url("/api/auth/refresh"), jsonRequest(Map.of("refreshToken", refreshToken)), String.class);

        ResponseEntity<String> reuseResponse = restTemplate.postForEntity(
                url("/api/auth/refresh"),
                jsonRequest(Map.of("refreshToken", refreshToken)),
                String.class
        );

        assertThat(reuseResponse.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(reuseResponse.getBody()).contains("Refresh token reuse detected");
    }

    @Test
    void authenticatedSessionEndpointReturnsCurrentUserContext() {
        ResponseEntity<String> loginResponse = restTemplate.postForEntity(
                url("/api/auth/login"),
                jsonRequest(Map.of("email", "admin@retailbank.local", "password", "admin123")),
                String.class
        );

        String accessToken = JsonPath.read(loginResponse.getBody(), "$.accessToken");
        String refreshToken = JsonPath.read(loginResponse.getBody(), "$.refreshToken");
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<String> sessionResponse = restTemplate.exchange(
                url("/api/auth/session"),
                org.springframework.http.HttpMethod.POST,
                new HttpEntity<>(Map.of("refreshToken", refreshToken), headers),
                String.class
        );

        assertThat(sessionResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(sessionResponse.getBody()).contains("admin@retailbank.local");
        assertThat(sessionResponse.getBody()).contains("Retail banking mobile app session renewal");
        assertThat(sessionResponse.getBody()).contains("POST /api/auth/refresh");
    }

    @Test
    void bankAccountDetailsAreProtectedByAccessToken() {
        ResponseEntity<String> loginResponse = restTemplate.postForEntity(
                url("/api/auth/login"),
                jsonRequest(Map.of("email", "admin@retailbank.local", "password", "admin123")),
                String.class
        );

        String accessToken = JsonPath.read(loginResponse.getBody(), "$.accessToken");
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<String> accountResponse = restTemplate.exchange(
                url("/api/banking/accounts/me"),
                org.springframework.http.HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertThat(accountResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(accountResponse.getBody()).contains("XXXX-XXXX-XXXX-4821");
        assertThat(accountResponse.getBody()).contains("125430.75");
    }

    @Test
    void expiredAccessTokenGuidanceExplainsRefreshStep() {
        ResponseEntity<String> loginResponse = restTemplate.postForEntity(
                url("/api/auth/login"),
                jsonRequest(Map.of("email", "admin@retailbank.local", "password", "admin123")),
                String.class
        );

        String refreshToken = JsonPath.read(loginResponse.getBody(), "$.refreshToken");
        String expiredAccessToken = createExpiredAccessTokenForAdmin();

        ResponseEntity<String> guidanceResponse = restTemplate.postForEntity(
                url("/api/auth/refresh-guidance"),
                jsonRequest(Map.of(
                        "expiredAccessToken", expiredAccessToken,
                        "refreshToken", refreshToken
                )),
                String.class
        );

        assertThat(guidanceResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(guidanceResponse.getBody()).contains("/api/auth/refresh");
        assertThat(guidanceResponse.getBody()).contains("access token is expired");
    }

    private HttpEntity<Map<String, String>> jsonRequest(Map<String, String> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private String createExpiredAccessTokenForAdmin() {
        long now = System.currentTimeMillis();
        String secret = "dev-only-refresh-token-secret-for-demo-1234567890";
        javax.crypto.SecretKey key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return io.jsonwebtoken.Jwts.builder()
                .issuer("refresh-token-security-demo")
                .subject("admin@retailbank.local")
                .claim("role", "ADMIN")
                .claim("fullName", "Aisha Admin")
                .claim("token_use", "access")
                .issuedAt(new java.util.Date(now - 10_000))
                .expiration(new java.util.Date(now - 5_000))
                .signWith(key)
                .compact();
    }
}

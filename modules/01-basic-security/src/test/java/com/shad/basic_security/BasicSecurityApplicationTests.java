package com.shad.basic_security;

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
class BasicSecurityApplicationTests {
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

	@Test
	void contextLoads() {
	}

    @Test
    void loginReturnsOkForConfiguredAdminUser() {
        HttpEntity<Void> request = new HttpEntity<>(new HttpHeaders());

        ResponseEntity<String> response = restTemplate.withBasicAuth("admin@example.com", "admin123").postForEntity(
                "http://localhost:" + port + "/api/users/login",
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("login successful for admin@example.com");
    }

    @Test
    void loginReturnsUnauthorizedForInvalidCredentials() {
        HttpEntity<Void> request = new HttpEntity<>(new HttpHeaders());

        ResponseEntity<String> response = restTemplate.withBasicAuth("admin@example.com", "wrong-password").postForEntity(
                "http://localhost:" + port + "/api/users/login",
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void adminAccessReviewReturnsOkForAdminUser() {
        ResponseEntity<String> response = restTemplate.withBasicAuth("admin@example.com", "admin123").getForEntity(
                "http://localhost:" + port + "/api/users/admin/access-review",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"requestedBy\":\"admin@example.com\"");
        assertThat(response.getBody()).contains("\"totalUsers\":3");
        assertThat(response.getBody()).contains("\"adminUsers\":1");
        assertThat(response.getBody()).contains("\"disabledUsers\":1");
    }

    @Test
    void adminAccessReviewReturnsForbiddenForNonAdminUser() {
        ResponseEntity<String> response = restTemplate.withBasicAuth("analyst@example.com", "user123").getForEntity(
                "http://localhost:" + port + "/api/users/admin/access-review",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void adminAccessReviewReturnsUnauthorizedWithoutAuthentication() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/users/admin/access-review",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void disabledAccountsReviewReturnsOkForAdminUser() {
        ResponseEntity<String> response = restTemplate.withBasicAuth("admin@example.com", "admin123").getForEntity(
                "http://localhost:" + port + "/api/users/support/disabled-accounts",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"requestedBy\":\"admin@example.com\"");
        assertThat(response.getBody()).contains("\"disabledAccountCount\":1");
        assertThat(response.getBody()).contains("\"email\":\"disabled.user@example.com\"");
        assertThat(response.getBody()).contains("\"name\":\"Disabled User\"");
    }

    @Test
    void disabledAccountsReviewReturnsForbiddenForNonAdminUser() {
        ResponseEntity<String> response = restTemplate.withBasicAuth("analyst@example.com", "user123").getForEntity(
                "http://localhost:" + port + "/api/users/support/disabled-accounts",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void disabledAccountsReviewReturnsUnauthorizedWithoutAuthentication() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/users/support/disabled-accounts",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void adminCanDisableAnExistingUserAccount() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(Map.of("email", "disabled.user@example.com"), headers);

        ResponseEntity<String> response = restTemplate.withBasicAuth("admin@example.com", "admin123").postForEntity(
                "http://localhost:" + port + "/api/users/admin/disable-account",
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"email\":\"disabled.user@example.com\"");
        assertThat(response.getBody()).contains("\"status\":\"already-disabled\"");
    }

    @Test
    void nonAdminCannotDisableUserAccount() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(Map.of("email", "disabled.user@example.com"), headers);

        ResponseEntity<String> response = restTemplate.withBasicAuth("analyst@example.com", "user123").postForEntity(
                "http://localhost:" + port + "/api/users/admin/disable-account",
                request,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }
}

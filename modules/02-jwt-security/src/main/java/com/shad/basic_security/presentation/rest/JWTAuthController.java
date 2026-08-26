package com.shad.basic_security.presentation.rest;

import com.shad.basic_security.application.auth.JWTSecurityApplication;
import com.shad.basic_security.application.auth.JWTTokenRequest;
import com.shad.basic_security.application.auth.JWTTokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/jwt-security")
public class JWTAuthController {

    private final JWTSecurityApplication jwtSecurityApplication;

    public JWTAuthController(JWTSecurityApplication jwtSecurityApplication) {
        this.jwtSecurityApplication = jwtSecurityApplication;
    }

    @PostMapping("/auth/authToken")
    public ResponseEntity<JWTTokenResponse> getToken(@Valid @RequestBody JWTTokenRequest request) {
        return ResponseEntity.ok(jwtSecurityApplication.getToken(request));
    }
}

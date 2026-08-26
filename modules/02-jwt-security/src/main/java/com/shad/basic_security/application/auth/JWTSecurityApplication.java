package com.shad.basic_security.application.auth;

import com.shad.basic_security.domain.auth.JWTSecurityService;
import com.shad.basic_security.domain.model.Users;
import com.shad.basic_security.infrastructure.persistence.UsersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service("jwtSecurityApplicationService")
public class JWTSecurityApplication {

    private static final Logger log = LoggerFactory.getLogger(JWTSecurityApplication.class);
    private final JWTSecurityService jwtSecurityService;
    private final UsersRepository repo;
    private final AuthenticationManager manager;

    public JWTSecurityApplication(JWTSecurityService jwtSecurityService, UsersRepository repo, AuthenticationManager manager) {
        this.jwtSecurityService = jwtSecurityService;
        this.repo = repo;
        this.manager = manager;
    }

    public JWTTokenResponse getToken(final JWTTokenRequest request) {
        String userEmail = request.email().trim().toLowerCase();
        log.info("Authenticating user {}", userEmail);
        manager.authenticate(new UsernamePasswordAuthenticationToken(userEmail, request.password()));
        Users user = repo.findByEmailIgnoreCase(userEmail).orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        log.info("User {} authenticated successfully", userEmail);

        return JWTTokenResponse.builder()
                .token(jwtSecurityService.generateToken(user))
                .tokenType("Bearer")
                .expiresInSeconds(jwtSecurityService.getExpiration())
                .build();
    }
}

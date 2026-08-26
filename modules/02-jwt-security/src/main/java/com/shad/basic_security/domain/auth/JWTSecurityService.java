package com.shad.basic_security.domain.auth;

import com.shad.basic_security.domain.model.Users;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JWTSecurityService {
    private final SecretKey key;
    private final long expiration;

    public JWTSecurityService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-seconds}") long expiration) {
        if (secret.length() < 32) throw new IllegalArgumentException("JWT secret must be at least 32 characters");
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generateToken(Users u) {
        Instant now = Instant.now();
        return Jwts.builder().subject(u.getEmail())
                .claim("role", u.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expiration)))
                .signWith(key).compact();
    }

    public String extractUsername(String token) {
        return parse(token).getSubject();
    }

    public boolean isValid(String token, String email) {
        try {
            Claims c = parse(token);
            return c.getSubject().equalsIgnoreCase(email) && c.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public long getExpiration() {
        return expiration;
    }
}
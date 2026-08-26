package com.shad.basic_security.application.auth;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class JWTTokenResponse {
    private String token;
    private String tokenType;
    private long expiresInSeconds;
}

package com.shad.basic_security.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shad.basic_security.infrastructure.security.JWTAuthenticationFilter;
import com.shad.basic_security.presentation.rest.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        String authHeader = request.getHeader("Authorization");
        String message = (String) request.getAttribute(JWTAuthenticationFilter.JWT_ERROR_MESSAGE_ATTRIBUTE);

        if (message == null || message.isBlank()) {
            if (authHeader == null || authHeader.isBlank()) {
                message = "Authentication is required. First log in and send the JWT in the Authorization header as 'Bearer <token>'.";
            } else if (!authHeader.startsWith("Bearer ")) {
                message = "The Authorization header format is invalid. Use 'Bearer <token>'.";
            } else {
                message = "Your JWT token is missing, expired, or invalid. Please log in again and try with a valid token.";
            }
        }

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), ApiErrorResponse.of(HttpStatus.UNAUTHORIZED, message, request));
    }
}

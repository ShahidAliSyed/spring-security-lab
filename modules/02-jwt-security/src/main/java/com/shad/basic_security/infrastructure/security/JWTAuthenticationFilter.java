package com.shad.basic_security.infrastructure.security;

import com.shad.basic_security.domain.auth.JWTSecurityService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {
    public static final String JWT_ERROR_MESSAGE_ATTRIBUTE = "jwtErrorMessage";

    private final JWTSecurityService jwtSecurityService;
    private final JWTUserDetailsService users;

    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && !authHeader.isBlank() && !authHeader.startsWith("Bearer ")) {
            request.setAttribute(JWT_ERROR_MESSAGE_ATTRIBUTE, "The Authorization header format is invalid. Use 'Bearer <token>'.");
        }

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                if (token.isBlank()) {
                    request.setAttribute(JWT_ERROR_MESSAGE_ATTRIBUTE, "The JWT token is empty. Please log in again and send a valid token.");
                    chain.doFilter(request, response);
                    return;
                }
                String email = jwtSecurityService.extractUsername(token);
                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    var loadUserByUsername = users.loadUserByUsername(email);
                    if (jwtSecurityService.isValid(token, loadUserByUsername.getUsername())) {
                        var auth = new UsernamePasswordAuthenticationToken(loadUserByUsername, null, loadUserByUsername.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                        log.debug("Authenticated request {} {} for {}", request.getMethod(), request.getRequestURI(), email);
                    } else {
                        request.setAttribute(JWT_ERROR_MESSAGE_ATTRIBUTE, "Your JWT token is invalid or expired. Please log in again and try with a valid token.");
                    }
                }
            } catch (Exception e) {
                request.setAttribute(JWT_ERROR_MESSAGE_ATTRIBUTE, "Your JWT token is invalid or expired. Please log in again and try with a valid token.");
                log.warn("JWT authentication failed for {} {}: {}", request.getMethod(), request.getRequestURI(), e.getMessage());
            }
        }
        chain.doFilter(request, response);
    }
}
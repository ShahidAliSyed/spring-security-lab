package com.shad.basic_security.domain.model;

public record AdminUser(String username, String password, String role) {
    public static final String DEFAULT_USERNAME = "admin";
    public static final String DEFAULT_PASSWORD = "admin123";
    public static final String DEFAULT_ROLE = "ADMIN";
}

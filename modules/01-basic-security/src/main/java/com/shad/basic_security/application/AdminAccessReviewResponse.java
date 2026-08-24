package com.shad.basic_security.application;

public record AdminAccessReviewResponse(
        String requestedBy,
        long totalUsers,
        long adminUsers,
        long disabledUsers) {
}

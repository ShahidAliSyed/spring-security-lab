package com.shad.basic_security.application;

public record DisableAccountResponse(
        String email,
        String status,
        boolean disabled,
        String updatedBy) {
}

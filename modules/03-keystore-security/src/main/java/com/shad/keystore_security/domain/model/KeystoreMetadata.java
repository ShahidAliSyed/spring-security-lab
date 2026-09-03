package com.shad.keystore_security.domain.model;

public record KeystoreMetadata(
        String keyStoreType,
        String keyStoreLocation,
        String alias,
        String certificateSubject,
        String certificateIssuer,
        String certificateSerialNumber,
        String certificateValidFrom,
        String certificateValidUntil
) {
}

package com.shad.keystore_security.presentation.rest;

import com.shad.keystore_security.domain.model.KeystoreMetadata;

public record KeystoreOverviewResponse(
        String protocol,
        int port,
        String keyStore,
        String keyAlias,
        KeystoreMetadata metadata
) {
}

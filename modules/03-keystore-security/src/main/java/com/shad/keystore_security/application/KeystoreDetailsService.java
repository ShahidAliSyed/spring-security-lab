package com.shad.keystore_security.application;

import com.shad.keystore_security.domain.model.KeystoreMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class KeystoreDetailsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(KeystoreDetailsService.class);
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.ROOT).withZone(ZoneOffset.UTC);

    @Value("${server.ssl.key-store}")
    private Resource keyStoreResource;

    @Value("${server.ssl.key-store-password}")
    private String keyStorePassword;

    @Value("${server.ssl.key-store-type}")
    private String keyStoreType;

    @Value("${server.ssl.key-alias}")
    private String keyAlias;

    public KeystoreMetadata readKeystoreMetadata() {
        try (InputStream inputStream = keyStoreResource.getInputStream()) {
            KeyStore keyStore = KeyStore.getInstance(keyStoreType);
            keyStore.load(inputStream, keyStorePassword.toCharArray());

            X509Certificate certificate = (X509Certificate) keyStore.getCertificate(keyAlias);
            if (certificate == null) {
                throw new IllegalStateException("Certificate not found for alias: " + keyAlias);
            }

            LOGGER.info("Loaded certificate metadata for alias {} from {}", keyAlias, keyStoreResource.getURI());

            return new KeystoreMetadata(
                    keyStoreType,
                    keyStoreResource.getURI().toString(),
                    keyAlias,
                    certificate.getSubjectX500Principal().getName(),
                    certificate.getIssuerX500Principal().getName(),
                    certificate.getSerialNumber().toString(16),
                    DATE_FORMATTER.format(certificate.getNotBefore().toInstant()),
                    DATE_FORMATTER.format(certificate.getNotAfter().toInstant())
            );
        } catch (Exception exception) {
            LOGGER.error("Failed to read keystore metadata", exception);
            throw new IllegalStateException("Unable to read TLS keystore metadata", exception);
        }
    }
}

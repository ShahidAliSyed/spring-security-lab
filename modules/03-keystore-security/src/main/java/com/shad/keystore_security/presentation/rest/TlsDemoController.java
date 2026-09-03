package com.shad.keystore_security.presentation.rest;

import com.shad.keystore_security.application.KeystoreDetailsService;
import com.shad.keystore_security.domain.model.KeystoreMetadata;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tls")
public class TlsDemoController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TlsDemoController.class);

    private final KeystoreDetailsService keystoreDetailsService;

    @Value("${server.port}")
    private int serverPort;

    @Value("${server.ssl.key-store}")
    private String keyStoreLocation;

    @Value("${server.ssl.key-alias}")
    private String keyAlias;

    public TlsDemoController(KeystoreDetailsService keystoreDetailsService) {
        this.keystoreDetailsService = keystoreDetailsService;
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping(HttpServletRequest request) {
        LOGGER.info("TLS ping received from {}:{}", request.getRemoteAddr(), request.getRemotePort());
        return ResponseEntity.ok("TLS is active. You reached this endpoint over HTTPS.");
    }

    @GetMapping("/keystore")
    public ResponseEntity<KeystoreOverviewResponse> keystore() {
        KeystoreMetadata metadata = keystoreDetailsService.readKeystoreMetadata();
        return ResponseEntity.ok(new KeystoreOverviewResponse(
                "HTTPS",
                serverPort,
                keyStoreLocation,
                keyAlias,
                metadata
        ));
    }
}

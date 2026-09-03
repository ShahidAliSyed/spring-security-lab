# Keystore and TLS Interview Notes

## Core concepts

### What is TLS?
TLS (Transport Layer Security) provides confidentiality, integrity, and endpoint authentication for data in transit.

### What is a keystore?
A keystore stores private keys and certificates. In Java/Spring Boot, it is commonly JKS or PKCS12.

### Why does HTTPS need a keystore?
The server must prove identity using a certificate whose private key is only known to the server.

## Common interview questions

### 1) Difference between keystore and truststore
- Keystore: what **I present** (my private key + cert)
- Truststore: what **I trust** (CA/public certs of remote parties)

### 2) Why PKCS12 over JKS?
PKCS12 is the modern interoperable standard, widely supported across platforms and tools.

### 3) What happens in a TLS handshake (high-level)?
1. ClientHello (cipher suites, TLS versions)
2. ServerHello + certificate
3. Key exchange and session key derivation
4. Encrypted communication starts

### 4) Why does local self-signed cert show warnings?
Because browser/client truststore does not trust the issuing authority (self-signed cert).

### 5) How to rotate certificates safely?
- Issue new cert before expiry
- Deploy with overlap period
- Reload/restart with new keystore
- Revoke compromised certs where applicable

## Spring Boot configuration points

- `server.ssl.enabled=true`
- `server.ssl.key-store=classpath:...`
- `server.ssl.key-store-password=...`
- `server.ssl.key-store-type=PKCS12`
- `server.ssl.key-alias=...`

## Production best practices

1. Never hardcode keystore passwords in source control.
2. Store secrets in vault/KMS/environment-injected secret stores.
3. Use CA-signed certificates for public or internal production endpoints.
4. Enable certificate expiry monitoring and alerting.
5. Keep strong ciphers/TLS versions; disable legacy protocols.
6. Document certificate ownership and renewal process.

## Demo module talking points

- Endpoint `/api/tls/ping` validates HTTPS route works.
- Endpoint `/api/tls/keystore` shows certificate subject, issuer, serial, validity.
- `GlobalExceptionHandler` centralizes API error payload format.
- Structured logging demonstrates operation and failure visibility.

# Keystore Security Module Specification

## 1. Scope

This specification defines module `03-keystore-security`, a Spring Boot HTTPS demonstration module that proves TLS termination through a PKCS12 keystore and exposes inspection endpoints.

## 2. Functional requirements

1. The module shall start an HTTPS server on port `8443`.
2. The module shall configure SSL from `classpath:keystore-security-local.p12`.
3. The module shall expose `GET /api/tls/ping` and return a plain success message.
4. The module shall expose `GET /api/tls/keystore` and return server-side certificate metadata.
5. The module shall produce structured JSON errors for handled and unhandled exceptions.
6. The module shall log keystore read success and server-side errors.

## 3. Non-functional requirements

1. Java 17 runtime compatibility.
2. Spring Boot 3.5.x compatibility via parent BOM.
3. Startup should fail fast if SSL keystore configuration is invalid.
4. Certificate metadata retrieval should be deterministic and read-only.

## 4. API contract

### 4.1 GET /api/tls/ping
- Response: `200 text/plain`
- Body: `TLS is active. You reached this endpoint over HTTPS.`

### 4.2 GET /api/tls/keystore
- Response: `200 application/json`
- Fields:
  - protocol
  - port
  - keyStore
  - keyAlias
  - metadata

### 4.3 Error model
- Response body fields:
  - timestamp
  - status
  - error
  - message
  - path

## 5. Security assumptions

1. Keystore password in this module is for local lab/demo only.
2. The bundled certificate is self-signed and not trusted by default clients.
3. Real systems must externalize secrets and use trusted CA certificates.

## 6. Observability

- INFO logs for successful keystore metadata loading and ping requests.
- ERROR logs for exception cases through global handler.

## 7. Build and run

- Build: `mvn -pl modules/03-keystore-security test`
- Run: `mvn -pl modules/03-keystore-security spring-boot:run`

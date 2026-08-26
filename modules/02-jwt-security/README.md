# Module 02: JWT Security

This module is the next stage of the lab after the Basic Security module.

## Purpose

The goal is to move from HTTP Basic authentication to token-based authentication using JWT. This demonstrates a more modern security pattern used in REST APIs and microservices.

## Current status

This module now includes:

- JWT login endpoint
- JWT request filter
- database-backed user lookup
- protected document APIs
- Postman and curl examples under `postman/`

## Package layout

- `presentation` for controllers and API error responses
- `application` for use cases and request/response models
- `domain` for business entities and JWT token logic
- `infrastructure` for persistence, security filters, and Spring config

## Planned learning goals

- JWT generation and validation
- login endpoint returning access token
- authorization using token claims
- role-based authorization with JWT claims
- refresh token flow
- secure secret management
- stateless security design

## Expected pattern

The design will likely include:

- login endpoint that validates credentials
- JWT issuer and secret configuration
- custom authentication filter or `AuthenticationManager`
- JWT claims for user identity and roles
- request filtering for protected endpoints
- per-role authorization checks

## Example architecture

```text
Client
  -> POST /api/auth/login
  -> receives JWT
  -> sends Authorization: Bearer <token>
  -> server validates token and checks roles
```

## Typical JWT claims

```json
{
  "sub": "user@example.com",
  "role": "ADMIN",
  "iat": 1710000000,
  "exp": 1710003600
}
```

## Available APIs

1. `POST /api/jwt-security/auth/authToken`
2. `GET /api/jwt-security/documents`
3. `GET /api/jwt-security/documents/{id}`
4. `POST /api/jwt-security/documents`
5. `DELETE /api/jwt-security/documents/{id}`

## API examples

- Postman collection: `postman/jwt-security-postman-collection.json`
- Curl examples: `postman/jwt-security-sample-curl.sh`

## Notes

- JWT is stateless and should be used with secure signing and proper expiration.
- Keep secrets in environment variables, not hardcoded in source control.
- Prefer short-lived access tokens with refresh token rotation in production systems.

## Related module

For the current working example, refer to:

```text
modules/01-basic-security
```

This module contains the Base Security setup and role-based authorization examples that will be adapted to JWT.

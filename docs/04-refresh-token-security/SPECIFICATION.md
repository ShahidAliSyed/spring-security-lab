# Refresh Token Security Specification

## 1. Purpose

Module `04-refresh-token-security` demonstrates a realistic end-to-end refresh-token flow for a banking API.

## 2. Scope

The module shall focus only on:

1. user login
2. access-token-protected bank account retrieval
3. access token expiry behavior
4. refresh token use after expiry
5. refresh token persistence, mapping, rotation, and replay detection

## 3. Functional requirements

1. The system shall authenticate by email and password.
2. The login endpoint shall issue an access token and refresh token.
3. The system shall persist the refresh token id against the authenticated user.
4. The bank account endpoint shall require a valid JWT access token.
5. The system shall reject expired access tokens on the protected banking endpoint.
6. The refresh endpoint shall accept only valid refresh tokens.
7. The refresh endpoint shall load the persisted refresh-token record by token id.
8. The refresh endpoint shall verify the refresh token's `user_id` matches the persisted user mapping.
9. The refresh endpoint shall revoke the old refresh-token record after successful use.
10. The refresh endpoint shall create and persist a replacement refresh-token record.
11. The system shall reject replay of a previously rotated refresh token.
12. The module shall expose a guidance endpoint to explain the expired-access-token-to-refresh flow.

## 4. API endpoints

- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/session`
- `POST /api/auth/refresh-guidance`
- `GET /api/banking/accounts/me`

## 5. Security rules

1. Access tokens are short-lived and stateless.
2. Refresh tokens are persisted server-side for stateful lifecycle control.
3. The system shall not allow refresh-token reuse after rotation.
4. Protected banking APIs must never be accessible with a refresh token.

## 6. Persistence model

### app_users
Stores demo banking users.

### refresh_tokens
Stores token id, user mapping, expiry, revocation, and rotation linkage.

### bank_accounts
Stores one bank account per demo user for protected retrieval.

## 7. Observability

The module shall log:

- login issuance events
- refresh rotation events
- replay detection warnings
- expired access token access attempts
- bank-account retrieval events
- request latency and client IP

## 8. Demo assumptions

1. H2 is used for local repeatability.
2. Shared secret signing is used for demo simplicity.
3. The guidance endpoint exists only to explain the lifecycle more clearly in the lab.

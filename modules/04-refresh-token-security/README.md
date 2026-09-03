# Module 04: Refresh Token Security

This module demonstrates an end-to-end banking session renewal flow where a short-lived JWT access token protects bank-account APIs and a refresh token is used only after the access token expires.

The module assumes the shared `users` table already exists and does **not** recreate or drop it.

## Focus

The module is intentionally narrow: it shows the exact lifecycle of login, protected API access, access-token expiry, refresh-token usage, refresh-token rotation, and replay detection.

## Real-world banking scenario

A retail banking mobile app signs in a customer and stores two tokens:

- an **access token** used to call the secured bank account endpoint
- a **refresh token** whose id is stored server-side and mapped to the same user in the database

When the access token expires, the mobile app cannot read account details anymore. It must call the refresh endpoint with the stored refresh token, receive a new token pair, and retry the secure banking API.

## What this module includes

- actual login endpoint
- actual refresh-token endpoint
- secured bank-account-details endpoint protected by JWT access token
- refresh-token id stored in DB and mapped to the authenticated user
- refresh-token rotation on each successful refresh
- refresh-token replay/reuse detection
- explicit expired-token guidance flow for the end-to-end demo
- request logging and refresh lifecycle logging
- detailed code comments in refresh lifecycle code
- integration tests, Postman, curl, and specification docs

## End-to-end flow

1. `POST /api/auth/login`
2. client stores `accessToken`, `refreshToken`, and refresh-token id semantics remain on server side
3. `GET /api/banking/accounts/me` with Bearer access token succeeds
4. access token expires
5. protected banking API returns unauthorized / expired-token guidance
6. client calls `POST /api/auth/refresh`
7. server verifies refresh token id belongs to the same user in DB
8. server revokes old refresh token record and stores a new refresh token id for that user
9. client retries `GET /api/banking/accounts/me` with new access token

## API specification

Base URL:

```text
http://localhost:8084/api
```

### 1) Login

`POST /auth/login`

```json
{
  "email": "admin@retailbank.local",
  "password": "admin123"
}
```

Returns:

- access token
- access token expiry
- refresh token
- refresh token expiry
- refresh token id

### 2) Refresh token

`POST /auth/refresh`

```json
{
  "refreshToken": "..."
}
```

Behavior:

1. parse refresh JWT
2. verify `token_use=refresh`
3. load refresh-token record by token id from DB
4. verify DB record user matches JWT `user_id`
5. reject revoked or expired tokens
6. create new access token
7. rotate refresh token and persist new token id for that user

### 3) Bank account details

`GET /banking/accounts/me`

Header:

```text
Authorization: Bearer <access-token>
```

Example success payload includes:

- customer email
- masked account number
- account type
- balance
- currency

### 4) Session insight

`POST /auth/session`

This explains the active session and includes the recommended next action when the access token expires.

### 5) Expired token guidance

`POST /auth/refresh-guidance`

This endpoint exists for the lab demo and confirms the flow: if the access token is already expired and the refresh token is still valid, the next step is `/api/auth/refresh`.

## Persistence model

### app_users
- user identity and credentials

### refresh_tokens
- refresh token id (`token_id`)
- user mapping (`user_id`)
- issue and expiry timestamps
- revoked flag
- replacement token id after rotation

### bank_accounts
- user mapping (`user_id`)
- masked account number
- account type
- balance
- currency code

## Logging

- login token issuance with refresh token id
- refresh processing start
- expired access token guidance path
- refresh token rotation success
- refresh token replay detection warnings
- secure bank-account access logs
- request path, client IP, status, latency

## Postman

```text
modules/04-refresh-token-security/postman/refresh-token-security-postman-collection.json
```

## curl

```text
modules/04-refresh-token-security/postman/refresh-token-security-sample-curl.cmd
```

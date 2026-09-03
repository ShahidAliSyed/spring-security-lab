# Refresh Token Interview Notes

## What problem does a refresh token solve?
A refresh token lets the client obtain a new short-lived access token without forcing the user to log in again.

## Why not make the access token long-lived?
Long-lived access tokens increase the blast radius if stolen. Short-lived access tokens limit exposure.

## Why store refresh tokens server-side if JWT is stateless?
Because refresh tokens usually need revocation, rotation, session tracking, and replay detection. Pure stateless refresh tokens make that much harder.

## What is refresh token rotation?
Every successful refresh request invalidates the current refresh token and issues a new one.

## What is refresh token reuse detection?
If an old rotated refresh token is seen again, the system treats it as suspicious replay and rejects it.

## Keystore vs JWT secret question tie-in
TLS protects tokens in transit; refresh-token rotation limits damage if a token is stolen despite transport security.

## Production best practices

1. Store hashed refresh tokens or opaque token references.
2. Bind tokens to device/session metadata.
3. Revoke token families on suspected compromise.
4. Add logout and logout-all-sessions flows.
5. Rotate signing keys safely.
6. Add monitoring for abnormal refresh behavior.

## Debugging tips

- inspect `jti` claim on the refresh token
- inspect database row before and after refresh
- verify `revoked=true` after rotation
- verify old token fails on second use

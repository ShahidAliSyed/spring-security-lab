# Spring Security Lab

A practical Spring Security learning project focused on real-world authentication and authorization patterns using Spring Boot, Spring Security, PostgreSQL, and JPA.

This repository is organized as a multi-module lab:

| Module | Purpose | Current Status |
| --- | --- | --- |
| `modules/01-basic-security` | HTTP Basic authentication, DB-backed user auth, role-based authorization | Implemented |
| `modules/02-jwt-security` | JWT-based security learning module | Scaffolded / in progress |
| `modules/03-keystore-security` | HTTPS TLS keystore demo with certificate metadata API | Implemented |
| `modules/04-refresh-token-security` | Production-style refresh token rotation and replay detection demo | Implemented |

## Repository structure

```text
spring-security-lab/
+-- README.md
+-- pom.xml
+-- modules/
�   +-- 01-basic-security/
�   +-- 02-jwt-security/
�   +-- 03-keystore-security/
�   +-- 04-refresh-token-security/
+-- docs/
+-- postman/
+-- .gitignore
```

## Module 04: Refresh Token Security

This module demonstrates a narrow but realistic refresh-token design with:

- login issuing access + refresh tokens
- short-lived access token strategy
- refresh token rotation on each use
- server-side refresh token persistence
- replay detection for reused refresh tokens
- protected session endpoint
- integration tests, logging, Postman, and docs

See:

- `modules/04-refresh-token-security/README.md`
- `docs/04-refresh-token-security/SPECIFICATION.md`
- `docs/04-refresh-token-security/INTERVIEW.md`
- `modules/04-refresh-token-security/postman/refresh-token-security-postman-collection.json`
- `modules/04-refresh-token-security/postman/refresh-token-security-sample-curl.cmd`

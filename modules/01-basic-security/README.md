# Module 01: Basic Security

This module demonstrates database-backed basic authentication and role-based authorization in Spring Security.

## Purpose

The application authenticates users against PostgreSQL and validates credentials using BCrypt. Access to admin endpoints is restricted to users with the `ADMIN` role.

## Key features

- HTTP Basic authentication
- JPA + PostgreSQL user lookup
- BCrypt password matching
- role-based access control
- admin access review endpoint
- disabled-account review endpoint
- admin action to disable an account

## Application entry

```bash
cd modules/01-basic-security
./mvnw spring-boot:run
```

## Base URL

The app is configured with:

```text
http://localhost:8080
```

The server servlet context path is `/api`, so the actual API base is:

```text
http://localhost:8080/api
```

## Authentication model

The app loads the user by email from the `users` table and maps it into Spring Security `UserDetails`.

Fields used:

- `email` -> username
- `password_hash` -> stored BCrypt password
- `role` -> role name such as `ADMIN`, `USER`, `SUPPORT`
- `enabled` -> active/inactive status

## Security configuration

The module uses:

- `httpBasic()` for Basic Auth
- `requestMatchers("/users/admin/**").hasRole("ADMIN")`
- `@PreAuthorize("hasRole('ADMIN')")` for method-level protection

## API endpoints

### 1. Login

```http
POST /api/users/login
```

Uses HTTP Basic credentials.

Example:

```bash
curl -X POST "http://localhost:8080/api/users/login" \
  -u admin@example.com:admin123
```

### 2. Admin access review

```http
GET /api/users/admin/access-review
```

Admin only.

Example:

```bash
curl -u admin@example.com:admin123 \
  "http://localhost:8080/api/users/admin/access-review"
```

### 3. Disabled accounts review

```http
GET /api/users/support/disabled-accounts
```

Admin only.

Example:

```bash
curl -u admin@example.com:admin123 \
  "http://localhost:8080/api/users/support/disabled-accounts"
```

### 4. Disable account

```http
POST /api/users/admin/disable-account
```

Admin only.

Request body:

```json
{
  "email": "user@example.com"
}
```

Example:

```bash
curl -X POST "http://localhost:8080/api/users/admin/disable-account" \
  -u admin@example.com:admin123 \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com"}'
```

## Config file

Runtime database settings:

```yaml
modules/01-basic-security/src/main/resources/application.yaml
```

## Test profile

Tests use the H2 test configuration under:

```yaml
modules/01-basic-security/src/test/resources/application.yaml
```

## Notes

- The password in the database must be encoded with a Spring Security-compatible encoder such as BCrypt.
- The `role` string is normalized to a Spring Security role using the `ROLE_` prefix.
- `enabled=false` disables the account from authentication.

## Sample Postman collection

You can import:

```text
postman/basic-security-postman-collection.json
```

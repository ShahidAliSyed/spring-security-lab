# Spring Security Lab

A practical Spring Security learning project focused on real-world authentication and authorization patterns using Spring Boot, Spring Security, PostgreSQL, and JPA.

This repository is organized as a multi-module lab:

| Module | Purpose | Current Status |
| --- | --- | --- |
| `modules/01-basic-security` | HTTP Basic authentication, DB-backed user auth, role-based authorization | Implemented |
| `modules/02-jwt-security` | JWT-based security learning module | Scaffolded / in progress |

## Repository structure

```text
spring-security-lab/
├── README.md
├── pom.xml
├── modules/
│   ├── 01-basic-security/
│   │   ├── src/main/java
│   │   ├── src/main/resources
│   │   └── src/test/java
│   └── 02-jwt-security/
│       └── src/main/java
├── database/
├── docker/
├── docs/
├── postman/
└── .gitignore
```

## Quick start

### 1. Build the project

```bash
./mvnw clean install
```

or on Windows:

```powershell
mvnw.cmd clean install
```

### 2. Run module 01

```bash
cd modules/01-basic-security
./mvnw spring-boot:run
```

Then open the app on:

```text
http://localhost:8080
```

The application exposes endpoints under `/api` because the server context path is configured as `/api`.

## Module 01: Basic Security

This module demonstrates:

- HTTP Basic authentication
- database-backed user lookup
- BCrypt password verification
- role-based authorization using `ROLE_ADMIN`
- admin-only review and administrative action APIs

### Security model

The application authenticates users against the `users` table in PostgreSQL.

Key fields used by Spring Security:

- `email` -> username for login
- `password_hash` -> BCrypt-encoded password
- `role` -> role such as `ADMIN`, `USER`, `SUPPORT`
- `enabled` -> account active/inactive status

The security config applies:

- `requestMatchers("/users/admin/**").hasRole("ADMIN")`
- `@PreAuthorize("hasRole('ADMIN')")` on admin-sensitive methods

### Default database configuration

The runtime database configuration is defined in:

`modules/01-basic-security/src/main/resources/application.yaml`

Default values:

- host: `localhost`
- port: `5432`
- database: `postgres`
- username: `postgres`
- password: `Postgres1234`

These can be overridden using environment variables:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=basicsecurity
export DB_USERNAME=postgres
export DB_PASSWORD=your-password
```

### User table shape

The JPA entity maps to a `users` table with the following logical structure:

```text
users
├── id
├── created_at
├── email
├── enabled
├── name
├── password_hash
├── role
└── ...
```

### API specification: Module 01

All endpoints are under the base path:

```text
/api/users
```

#### 1) Login

- Method: `POST`
- Endpoint: `/api/users/login`
- Authentication: HTTP Basic Auth required
- Authorization: any authenticated user can call it
- Request: no JSON body required; credentials are supplied through Basic Auth
- Success Response: `200 OK`
- Response body:

```text
login successful for admin@example.com
```

Example:

```bash
curl -X POST "http://localhost:8080/api/users/login" \
  -u admin@example.com:admin123
```

Possible status codes:

- `200 OK` when username/password are valid
- `401 UNAUTHORIZED` when credentials are invalid or missing

#### 2) Admin access review

- Method: `GET`
- Endpoint: `/api/users/admin/access-review`
- Authentication: required
- Authorization: `ADMIN` role only
- Request: no body
- Success response: `200 OK`
- Response schema:

```json
{
  "requestedBy": "admin@example.com",
  "totalUsers": 3,
  "adminUsers": 1,
  "disabledUsers": 1
}
```

Example:

```bash
curl -u admin@example.com:admin123 \
  "http://localhost:8080/api/users/admin/access-review"
```

Possible status codes:

- `200 OK` for an authenticated admin
- `401 UNAUTHORIZED` if no credentials are provided
- `403 FORBIDDEN` if the user is authenticated but not an admin

#### 3) Disabled accounts review

- Method: `GET`
- Endpoint: `/api/users/support/disabled-accounts`
- Authentication: required
- Authorization: `ADMIN` role only
- Request: no body
- Success response: `200 OK`
- Response schema:

```json
{
  "requestedBy": "admin@example.com",
  "disabledAccountCount": 1,
  "disabledAccounts": [
    {
      "email": "disabled.user@example.com",
      "name": "Disabled User",
      "role": "USER"
    }
  ]
}
```

Example:

```bash
curl -u admin@example.com:admin123 \
  "http://localhost:8080/api/users/support/disabled-accounts"
```

Possible status codes:

- `200 OK` for an authenticated admin
- `401 UNAUTHORIZED` for missing credentials
- `403 FORBIDDEN` for non-admin users

#### 4) Disable account

- Method: `POST`
- Endpoint: `/api/users/admin/disable-account`
- Authentication: required
- Authorization: `ADMIN` role only
- Request body:

```json
{
  "email": "user@example.com"
}
```

- Success response: `200 OK`
- Response schema:

```json
{
  "email": "user@example.com",
  "status": "disabled",
  "disabled": true,
  "updatedBy": "admin@example.com"
}
```

Possible `status` values:

- `disabled` -> the user was successfully deactivated
- `already-disabled` -> the target account was already inactive
- `not-found` -> no matching user exists

Example:

```bash
curl -X POST "http://localhost:8080/api/users/admin/disable-account" \
  -u admin@example.com:admin123 \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com"}'
```

Possible status codes:

- `200 OK` for a valid admin action
- `401 UNAUTHORIZED` for missing credentials
- `403 FORBIDDEN` for non-admin users

### Notes on security design

This module intentionally demonstrates both:

- URL-based authorization via `requestMatchers(...)`
- method-level authorization via `@PreAuthorize(...)`

This is useful for layered protection and a good introduction to Spring Security patterns.

## Module 02: JWT Security

The second module is intended for JWT-based authentication and authorization.

Current state:

- project scaffold is present
- application class exists under `modules/02-jwt-security`
- no production JWT endpoints are implemented yet

The module is reserved for the next stage of the lab, where the project will evolve from Basic Auth to token-based security using JWT.

## Password handling

Passwords are stored as BCrypt hashes in the database.

Example format:

```text
{bcrypt}$2a$10$uR1fKTqwoItI9wt8mV7NL.TVWJJVYqesQrAgfX3aAgSBkUzHTb1v2
```

Spring Security compares submitted credentials with the stored hash using `BCryptPasswordEncoder`.

## Recommended next steps

1. Add a real JWT authentication module with login token generation
2. Add refresh token support
3. Add audit logging for admin actions
4. Add role/permission granularity beyond a single role field
5. Add database migration scripts (Flyway/Liquibase) instead of manual setup
6. Add real environment-based property management for secret values

## Contributing

This project is intended for learning and experimentation. Contributions are welcome if they improve documentation, security coverage, or realistic examples.

## License

This project is provided for educational and lab purposes.

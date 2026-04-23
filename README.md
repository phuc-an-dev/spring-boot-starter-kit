# Authentication Service

A Spring Boot authentication microservice with JWT-based security, email verification, token revocation, and role-based
access control.

## Tech Stack

- **Java 21** / **Spring Boot 3.5.5**
- Spring Security + OAuth2 Resource Server (JWT / HS256)
- Spring Data JPA + Flyway (MySQL in production, H2 in tests)
- Spring Cache + Caffeine (token revocation cache)
- ShedLock (distributed scheduler lock)
- MapStruct, Lombok
- JavaMail (SMTP / Gmail) — sent asynchronously
- SpringDoc OpenAPI (Swagger UI at `/swagger-ui.html`)
- JaCoCo for code coverage

## Prerequisites

| Requirement   | Version                            |
|---------------|------------------------------------|
| Java          | 21+                                |
| Maven Wrapper | included (`./mvnw`)                |
| MySQL         | 8.x on `localhost:3307` (dev only) |

## Quick Start

```bash
# 1. Clone the repo
git clone <repo-url>
cd authentication-service

# 2. Copy env template and fill in your values
cp .env.example .env
# Edit .env with your secrets (see Environment Variables section below)

# 3. Start MySQL (or use docker-compose)
docker-compose up mysql -d

# 4. Run in development mode
source .env  # or set vars in your shell / IDE run config
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Service is available at `http://localhost:8080/authentication`.  
Swagger UI: `http://localhost:8080/authentication/swagger-ui.html`  
Health: `http://localhost:8080/authentication/actuator/health`

### Run with Docker Compose (full stack)

```bash
cp .env.example .env   # fill in your values
docker-compose up --build
```

## Environment Variables

All sensitive configuration is passed through environment variables. **Never commit real values.**

Copy [.env.example](.env.example) to `.env` (git-ignored) and fill in the values.

### Required variables

| Variable                  | Description                                                                                         | Example                |
|---------------------------|-----------------------------------------------------------------------------------------------------|------------------------|
| `JWT_SECRET_KEY`          | 256-bit hex key for HS256 signing                                                                   | `openssl rand -hex 32` |
| `MAIL_USERNAME`           | Gmail address for sending verification emails                                                       | `you@gmail.com`        |
| `MAIL_PASSWORD`           | Gmail [App Password](https://support.google.com/accounts/answer/185833) (not your account password) | `abcd efgh ijkl mnop`  |
| `ADMIN_PASSWORD`          | Password for the seeded admin account                                                               | `Admin@SecurePass1`    |
| `SEEDER_MANAGER_PASSWORD` | Password for seeded manager account (dev profile)                                                   | `Manager@SecurePass1`  |
| `SEEDER_USER_PASSWORD`    | Password for seeded user account (dev profile)                                                      | `User@SecurePass1`     |
| `DB_PASSWORD`             | MySQL root password                                                                                 | `your_db_password`     |

### Optional variables (have defaults)

| Variable                   | Default                  | Description                         |
|----------------------------|--------------------------|-------------------------------------|
| `DB_HOST`                  | `localhost`              | MySQL host                          |
| `DB_PORT`                  | `3307`                   | MySQL port                          |
| `DB_NAME`                  | `authentication_service` | Database name                       |
| `DB_USERNAME`              | `root`                   | MySQL username                      |
| `ADMIN_EMAIL`              | `admin@gmail.com`        | Admin account email                 |
| `ADMIN_ORG_ID`             | `org-001`                | Admin organization ID               |
| `CLIENT_URL`               | `http://localhost:3001`  | Frontend URL (CORS + cookie domain) |
| `COOKIE_DOMAIN`            | `localhost`              | Domain for HTTP-only cookies        |
| `SERVER_PORT`              | `8080`                   | Server port                         |
| `ACCESS_TOKEN_EXPIRES_IN`  | `43200`                  | Access token TTL in seconds (12h)   |
| `REFRESH_TOKEN_EXPIRES_IN` | `2592000`                | Refresh token TTL in seconds (30d)  |

### Generating a JWT secret key

```bash
openssl rand -hex 32
```

### Setting up Gmail App Password

1. Enable 2-Step Verification on your Google account.
2. Go to **Google Account → Security → App Passwords**.
3. Generate a new App Password for "Mail".
4. Set `MAIL_PASSWORD` to the generated 16-character password (spaces optional).

## API Reference

Base path: `/authentication`

### Auth — `/api/v1/auths` (public)

| Method | Endpoint              | Description                                     |
|--------|-----------------------|-------------------------------------------------|
| `POST` | `/login`              | Login with email & password → JWT cookies       |
| `POST` | `/register`           | Register new account → sends verification email |
| `POST` | `/verify-email`       | Confirm 6-digit code (5-min expiry)             |
| `POST` | `/resend-verify-code` | Resend verification email                       |
| `POST` | `/refresh`            | Refresh access token via refresh cookie         |
| `POST` | `/logout`             | Revoke current token                            |

### Users — `/api/v1/users` (JWT required)

| Method   | Endpoint    | Required Permission | Notes                                           |
|----------|-------------|---------------------|-------------------------------------------------|
| `POST`   | `/`         | `user:create`       |                                                 |
| `GET`    | `/`         | `user:filter`       | Paginated: `?page=0&size=20&sort=email&dir=asc` |
| `GET`    | `/{userId}` | `user:read`         |                                                 |
| `GET`    | `/my-info`  | `user:self:read`    |                                                 |
| `DELETE` | `/{userId}` | `user:delete`       | Soft delete                                     |

### Pagination

`GET /api/v1/users` accepts standard Spring `Pageable` params:

```
?page=0&size=20&sort=email,asc
```

### Response format

```json
// Success
{ "success": true, "message": "Success", "data": { ... } }

// Paginated success
{ "success": true, "data": { "page": 0, "pageSize": 20, "totalPages": 5, "data": [...] } }

// Error
{ "success": false, "errorCode": 102, "message": "Validation failed", "errors": { ... } }
```

## Security

- JWT tokens stored as **HTTP-only, Secure, SameSite=Strict cookies** (`access_token`, `refresh_token`).
- `CookieBearerTokenResolver` reads the cookie first, then falls back to `Authorization: Bearer`.
- Every request validates the JWT signature and checks a **revocation blacklist** (cached in Caffeine, backed by
  `revoked_tokens` table).
- CORS locked to `CLIENT_URL`; only configured origins are allowed.
- Login returns the same error whether the email or password is wrong (prevents account enumeration).
- Verification codes generated with `SecureRandom`.
- Passwords: 8–32 characters with uppercase, lowercase, digit, and a special character (`.?!@&`).

## Role & Permission Model

| Role      | Permissions                                                                                                   |
|-----------|---------------------------------------------------------------------------------------------------------------|
| `USER`    | `user:self:read`, `user:update`                                                                               |
| `MANAGER` | `user:create`, `user:read`, `user:update`, `user:filter`, `organization:add_user`, `organization:remove_user` |
| `ADMIN`   | All permissions                                                                                               |

JWT `scope` claim format: `ROLE_<ROLE> perm1 perm2 ...`

## Database

Migrations managed by **Flyway**:

| Migration                             | Description                                     |
|---------------------------------------|-------------------------------------------------|
| `V1__init_schema.sql`                 | `user` and `user_verification` tables           |
| `V2__create_revoked_tokens_table.sql` | `revoked_tokens` table                          |
| `V3__create_shedlock_table.sql`       | `shedlock` table for distributed scheduler lock |

## Development Seeder

On `dev` profile startup, three users are seeded automatically:

| Email               | Role      | Password env var          |
|---------------------|-----------|---------------------------|
| `$ADMIN_EMAIL`      | `ADMIN`   | `ADMIN_PASSWORD`          |
| `manager@gmail.com` | `MANAGER` | `SEEDER_MANAGER_PASSWORD` |
| `user@gmail.com`    | `USER`    | `SEEDER_USER_PASSWORD`    |

Seeding is skipped if the email already exists.

## Testing

```bash
# Run all tests (H2 in-memory, no MySQL needed)
./mvnw test

# Run a specific test class
./mvnw test -Dtest=AuthServiceTest

# Run a specific test method
./mvnw test -Dtest=AuthServiceTest#givenValidLoginRequest_whenLogin_thenReturnLoginResponse

# Generate coverage report → target/site/jacoco/index.html
./mvnw verify
```

Tests use `@WebMvcTest` for controllers (security filters disabled) and `@ExtendWith(MockitoExtension.class)` for
services. `UserRepositoryTest` uses `@DataJpaTest` against H2.

## Project Structure

```
src/main/java/com/example/authenticationservice/
├── auth/           AuthController, AuthService, dto/
├── user/           User (entity), UserController, UserService, UserRepository, UserMapper, dto/
├── verification/   UserVerification (entity), UserVerificationService, MailService, dto/
├── token/          TokenService, TokenRevocationService, CookieService, RevokedToken (entity)
└── global/
    ├── config/     SecurityConfig, CacheConfig, AsyncConfig, SchedulingConfig,
    │               CustomJwtDecoder, ApplicationExceptionHandler, ...
    ├── entity/     BaseEntity (JPA audit superclass)
    ├── enums/      ErrorCode, Role, Permission
    ├── exception/  ApplicationException and subclasses
    ├── response/   ApiResponse, SuccessApiResponse, ErrorApiResponse, PageResponse
    ├── properties/ AppProperties, AdminProperties, MailProperties
    ├── constant/   ApplicationRegex, SecurityPermissions
    ├── utils/      SpecificationUtils
    └── seeder/     DevelopmentUserSeeder
```

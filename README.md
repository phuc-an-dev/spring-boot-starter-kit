# Authentication Service

A Spring Boot authentication microservice with JWT-based security, email verification, token revocation, and role-based access control.

## Tech Stack

- **Java 21** / **Spring Boot 3.5.5**
- Spring Security + OAuth2 Resource Server (JWT / HS256)
- Spring Data JPA + Flyway (MySQL in production, H2 in tests)
- MapStruct, Lombok
- JavaMail (SMTP / Gmail)
- JaCoCo for code coverage

## Prerequisites

| Requirement | Version |
|-------------|---------|
| Java | 21+ |
| Maven Wrapper | included (`./mvnw`) |
| MySQL | 8.x on `localhost:3307` (dev only) |

## Quick Start

```bash
# 1. Clone the repo
git clone <repo-url>
cd authentication-service

# 2. Start MySQL (dev profile requires localhost:3307)
# database: authentication_service, user: root, password: 1234

# 3. Run in development mode
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Service will be available at `http://localhost:8080/authentication`.

## Configuration

### `application-dev.yml` (key properties)

```yaml
app:
  jwtSecretKey: <your-256-bit-hex-key>
  accessTokenExpiresIn: 43200      # 12 hours (seconds)
  refreshTokenExpiresIn: 2592000   # 30 days (seconds)
  cookieDomain: localhost
  allowedOrigins:
    - http://localhost:3001
  admin:
    email: admin@gmail.com
    password: admin123
    organization-id: dev-org-001
```

Mail is sent via Gmail SMTPS (port 465). Set `spring.mail.username` and configure an App Password.

## API Reference

Base path: `/authentication`

### Auth — `/api/v1/auths` (public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/login` | Login with email & password → JWT cookies |
| `POST` | `/register` | Register new account → sends verification email |
| `POST` | `/verify-email` | Confirm 6-digit code (5-min expiry) |
| `POST` | `/resend-verify-code` | Resend verification email |
| `POST` | `/refresh` | Refresh access token via refresh cookie |
| `POST` | `/logout` | Revoke current token |

### Users — `/api/v1/users` (JWT required)

| Method | Endpoint | Required Permission |
|--------|----------|---------------------|
| `POST` | `/` | `user:create` |
| `GET` | `/` | `user:filter` |
| `GET` | `/{userId}` | `user:read` |
| `GET` | `/my-info` | `user:self:read` |
| `DELETE` | `/{userId}` | `user:delete` |

### Response format

```json
// Success
{ "success": true, "message": "Success", "data": { ... } }

// Error
{ "success": false, "errorCode": 102, "message": "Validation failed", "errors": { ... } }
```

## Security

- JWT tokens are stored as **HTTP-only cookies** (`access_token`, `refresh_token`).
- `CookieBearerTokenResolver` reads the cookie first, then falls back to `Authorization: Bearer`.
- Every request validates the JWT signature and checks a **revocation blacklist** (`revoked_tokens` table).
- Passwords must be 8–32 characters and contain uppercase, lowercase, digit, and a special character (`.?!@&`).

## Role & Permission Model

| Role | Permissions |
|------|-------------|
| `USER` | `user:self:read`, `user:update` |
| `MANAGER` | `user:create`, `user:read`, `user:update`, `user:filter`, `organization:add_user`, `organization:remove_user` |
| `ADMIN` | All permissions |

JWT `scope` claim format: `ROLE_<ROLE> perm1 perm2 ...`

## Database

Migrations are managed by **Flyway** (disabled in test profile):

| Migration | Description |
|-----------|-------------|
| `V1__init_schema.sql` | `user` and `user_verification` tables |
| `V2__create_revoked_tokens_table.sql` | `revoked_tokens` table with index on `expires_at` |

## Development Seeder

On `dev` profile startup, three users are seeded automatically:

| Email | Role |
|-------|------|
| `admin@gmail.com` | `ADMIN` |
| `manager@gmail.com` | `MANAGER` |
| `user@gmail.com` | `USER` |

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

Tests use `@WebMvcTest` for controllers (security filters disabled) and `@ExtendWith(MockitoExtension.class)` for services. `UserRepositoryTest` uses `@DataJpaTest` against H2.

## Project Structure

```
src/main/java/com/example/authenticationservice/
├── auth/           AuthController, AuthService, dto/
├── user/           User (entity), UserController, UserService, UserRepository, UserMapper, dto/
├── verification/   UserVerification (entity), UserVerificationService, MailService, dto/
├── token/          TokenService, TokenRevocationService, CookieService, RevokedToken (entity)
└── global/
    ├── config/     SecurityConfig, CustomJwtDecoder, ApplicationExceptionHandler, ...
    ├── entity/     BaseEntity (JPA audit superclass)
    ├── enums/      ErrorCode, Role, Permission
    ├── exception/  ApplicationException and subclasses
    ├── response/   ApiResponse, SuccessApiResponse, ErrorApiResponse, PageResponse
    ├── properties/ AppProperties, AdminProperties, MailProperties
    ├── constant/   ApplicationRegex, SecurityPermissions
    ├── utils/      SpecificationUtils
    └── seeder/     DevelopmentUserSeeder
```

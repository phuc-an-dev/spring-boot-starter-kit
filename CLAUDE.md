# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./mvnw clean package

# Run (requires MySQL on localhost:3307, uses dev profile)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Run all tests (uses H2 in-memory, profile=test is active by default)
./mvnw test

# Run a single test class
./mvnw test -Dtest=AuthServiceTest

# Run a single test method
./mvnw test -Dtest=AuthServiceTest#givenValidLoginRequest_whenLogin_thenReturnLoginResponse

# Generate JaCoCo coverage report (output: target/site/jacoco/index.html)
./mvnw verify
```

## Architecture

**Spring Boot 3.5.5 / Java 21** authentication service. Base URL: `http://localhost:8080/authentication`.

### Package structure (feature-based)

```
com.example.authenticationservice/
├── auth/           AuthController, AuthService, dto/{LoginRequest, LoginResponse}
├── user/           User (entity), UserController, UserService, UserRepository, UserMapper, dto/
├── verification/   UserVerification (entity), UserVerificationService, MailService, UserVerificationRepository, dto/
├── token/          TokenService (JWT generation/introspection), TokenRevocationService,
│                   RevokedToken (entity), RevokedTokenRepository, CookieService (HTTP-only cookies)
└── global/
    ├── config/     SecurityConfig, CustomJwtDecoder, CookieBearerTokenResolver,
    │               JwtAuthenticationEntryPoint, JpaAuditingConfig,
    │               ApplicationExceptionHandler, SchedulingConfig
    ├── entity/     BaseEntity (JPA audit superclass)
    ├── enums/      ErrorCode, Role, Permission
    ├── exception/  ApplicationException, ApplicationValidationException,
    │               AuthenticationException, EntityNotFoundException
    ├── response/   ApiResponse, SuccessApiResponse, ErrorApiResponse, PageResponse
    ├── properties/ AppProperties, AdminProperties, MailProperties
    ├── constant/   ApplicationRegex, SecurityPermissions
    ├── utils/      SpecificationUtils (JPA Specification helpers)
    └── seeder/     DevelopmentUserSeeder
```

### API endpoints

**Auth API** — `/api/v1/auths` (all public, no auth required)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/login` | Login, returns JWT cookies |
| POST | `/register` | Register, sends verification email |
| POST | `/verify-email` | Confirm 6-digit verification code (5-min expiry) |
| POST | `/resend-verify-code` | Resend verification email |
| POST | `/logout` | Revoke current token |
| POST | `/refresh` | Refresh JWT token |

**User API** — `/api/v1/users` (JWT required, method-level `@PreAuthorize`)

| Method | Path | Required permission |
|--------|------|---------------------|
| POST | `/` | `user:create` |
| GET | `/` | `user:filter` |
| GET | `/{userId}` | `user:read` |
| GET | `/my-info` | `user:self:read` |
| DELETE | `/{userId}` | `user:delete` |

### Security & JWT flow

Tokens are stored as HTTP-only cookies (`access_token`, `refresh_token`). `CookieBearerTokenResolver` checks the cookie first, then falls back to `Authorization: Bearer` header. On every authenticated request, `CustomJwtDecoder` calls `TokenService.introspect()` to validate signature, expiry, and revocation status (via `RevokedTokenRepository`) before Spring Security processes the JWT. JWT claims include `sub` (email), `organizationId`, `jti`, and `scope` (roles + permissions as space-separated string).

### Error handling

`ErrorCode` enum (`global/enums/`) is the single source of truth for all error states — each value carries `code` (int), `message` (String), and `httpStatus` (HttpStatus). `ApplicationException` wraps an `ErrorCode`. `ApplicationExceptionHandler` reads `ex.getErrorCode().getHttpStatus()` to set the response status, so no per-exception HTTP status configuration is needed. All error responses follow `ErrorApiResponse` with `errorCode`, `message`, `success: false`.

Key error codes: `VALIDATION_ERROR` (102, 400), `ENTITY_NOT_FOUND` (103, 404), `REFRESH_TOKEN_INVALID` (204, 401), `AUTHENTICATION_PERMISSION_DENIED` (1005, 403), `UNAUTHORIZED` (1007, 401), `UNKNOWN_ERROR` (99, 500).

### Database

- **MySQL** (dev, port 3307) — Flyway migrations in `src/main/resources/db/migration/`
  - `V1__init_schema.sql` — `user` and `user_verification` tables
  - `V2__create_revoked_tokens_table.sql` — `revoked_tokens` table (jti, revokedAt, expiresAt)
- **H2 in-memory** (test profile) — Flyway disabled, schema created via `ddl-auto: create-drop`
- `BaseEntity` (`global/entity/`) provides JPA audit fields (`createdAt`, `updatedAt`, `createdBy`, `modifiedBy`); `JpaAuditingConfig` populates `createdBy`/`modifiedBy` from `SecurityContextHolder`
- `User` entity uses `@SQLRestriction("is_deleted = false")` for soft deletes

### Role & permission model

`Role` enum defines three roles each with a fixed `Set<Permission>`:
- `USER` — `user:self:read`, `user:update`
- `MANAGER` — `user:create`, `user:read`, `user:update`, `user:filter`, `organization:add_user`, `organization:remove_user`
- `ADMIN` — all permissions

The JWT `scope` claim is built by `TokenService.buildScope()` as `ROLE_<ROLE> <permission1> <permission2> ...`. Method security uses `@PreAuthorize("hasAuthority('user:create')")` against these permission strings.

### Development seeder

`DevelopmentUserSeeder` (active on `dev` profile) seeds three users on startup: admin from `AdminProperties` (prefix `app.admin`), `manager@gmail.com` (MANAGER), and `user@gmail.com` (USER). It skips seeding if the email already exists.

### Test setup

Tests use `@WebMvcTest` (controller layer, filters disabled via `@AutoConfigureMockMvc(addFilters = false)`) and `@ExtendWith(MockitoExtension.class)` (service layer). `UserRepositoryTest` uses `@DataJpaTest` against H2. Test data is built via builder classes in `src/test/.../testdata/` (entity, request, response builders + `TestConstants`).

> **Note:** JaCoCo exclude paths in `pom.xml` still reference the old flat package layout (e.g. `configuration/**`, `entity/**`, `enums/**`) and should be updated to match the current structure: `global/config/**`, `global/entity/**`, `global/enums/**`, `global/exception/**`, `global/properties/**`, `global/constant/**`, `global/utils/**`, `global/seeder/**`, `auth/dto/**`, `user/dto/**`, `verification/dto/**`.

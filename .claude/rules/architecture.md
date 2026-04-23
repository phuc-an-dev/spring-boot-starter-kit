# Architecture Decisions

## Error handling

`ErrorCode` enum (`global/enums/`) is the **single source of truth** for all errors — each entry carries `code`,
`message`, and `httpStatus`. Always add a new `ErrorCode` value instead of throwing raw exceptions with inline messages.
`ApplicationExceptionHandler` derives the HTTP status from `ex.getErrorCode().getHttpStatus()` automatically.

## Adding a new feature

Follow the feature-based package layout: `auth/`, `user/`, `verification/`, `token/`. New domains get their own package
at the same level.

## JWT & cookies

Tokens live in HTTP-only, Secure, SameSite=Strict cookies (`access_token`, `refresh_token`). `CookieBearerTokenResolver`
checks cookies first, then falls back to `Authorization: Bearer`. On every authenticated request, `CustomJwtDecoder` →
`TokenService.introspect()` validates signature + expiry + revocation (Caffeine cache backed by `revoked_tokens` table).

## Soft deletes

`User` uses `@SQLRestriction("is_deleted = false")`. **Never call `repository.deleteById()`** for users — set
`isDeleted = true` and save.

## Async mail

`MailService.sendVerifyCode()` is `@Async` — failures are logged but do not propagate to the caller. Do not add `throws`
or `CompletableFuture` return unless the caller genuinely needs the result.

## Scheduled tasks

All `@Scheduled` methods in `TokenRevocationService` must have `@SchedulerLock` (ShedLock via JDBC) to prevent duplicate
execution in multi-instance deployments.

## Secrets

No secrets in source. All sensitive values come from env vars bound via `@ConfigurationProperties` (`AppProperties`,
`AdminProperties`, `MailProperties`). All three have `@Validated` — missing required vars fail at startup.

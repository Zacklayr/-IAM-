# IAM Platform — Security Test Plan

## Фактический результат после merge

В `main` добавлены security services и тесты из ветки `bcrypt-security-2026`.
Проверка `mvn clean verify` прошла успешно:

- Tests run: 67
- Failures: 0
- Errors: 0
- Skipped: 0

Покрыты: BCrypt, JWT, refresh tokens, TOTP, RBAC, ABAC, rate limiting,
account lockout, QR validation, assignment deadlines/permissions и audit list.

## Реализованные unit-проверки

- `PasswordServiceTest` — hash/verify/null/empty/invalid password.
- `JwtServiceTest` — generation, extraction, expiration и invalid token.
- `RefreshTokenServiceTest` — creation, hash lookup, expiry и revoke.
- `TotpServiceTest` — secret, URI, valid/invalid code.
- `RoleServiceTest`, `AbacServiceTest` — role/resource/ownership checks.
- `RateLimitServiceTest`, `LoginAttemptServiceTest` — request window и lockout.
- `AttendanceQrServiceTest` — expired, reused, tampered QR, group/student mismatch.
- `AssignmentSecurityServiceTest` — deadline, duplicate submission и grading.
- `AuditLogServiceTest` — event recording and filtering.

## Что тесты пока НЕ доказывают

- Нет auth REST controllers: register/login/MFA/refresh/logout не проходят
  end-to-end.
- Нет JWT filter и реальной Spring Security authorization chain для API.
- Большинство сервисов используют in-memory state; это не production persistence.
- Нет integration test с PostgreSQL/Flyway для domain data и audit.
- Нет MockMvc-проверок JSON error contract (`401/403/409/422/413`).
- Нет frontend end-to-end с реальными `/api/v1` endpoints.

## Следующий security gate

Добавить identity/access entity, controllers и DTO; подключить сервисы к
transactions и server-side authorization; затем повторить unit, MockMvc,
PostgreSQL integration и negative tests в CI.

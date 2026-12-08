# IAM Platform — Security Test Plan

## Текущий результат проверки

Security services и unit tests присутствуют. Последний `mvn clean verify`:
69 tests run, 0 failures, 6 errors. Все errors вызваны тем, что
`IamApplicationTests.contextLoads` не находит реализацию `AuthService`; пять
SpringBootTest сценариев refresh token повторно используют этот незагрузившийся
context.

Покрыты: BCrypt, JWT, refresh tokens, TOTP, RBAC, ABAC, rate limiting,
account lockout, QR validation, assignment deadlines/permissions и audit list.

## Существующие unit test classes

Классы присутствуют; из-за ошибки загрузки Spring context нельзя считать
полный test suite проходящим.

`AuditControllerSecurityTest` отдельно проходит 2 MockMvc-сценария: auditor
получает 200, student получает 403.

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

- `AuthController` объявлен, но реализация `AuthService` отсутствует;
  register/login/MFA/refresh/logout не работают end-to-end.
- Persistent `AuditService` и `AccountLockService` пока не интегрированы с
  auth/business flows; их persistence не проверена на чистом PostgreSQL.
- Нет JWT filter и реальной Spring Security authorization chain для API.
- Большинство сервисов используют in-memory state; это не production persistence.
- Нет integration test с PostgreSQL/Flyway для domain data и audit.
- Нет MockMvc-проверок JSON error contract (`401/403/409/422/413`).
- Нет frontend end-to-end с реальными `/api/v1` endpoints.

## Следующий security gate

Реализовать `AuthService`, persistent MFA challenge/secret и JWT filter;
подключить audit/lockout/access checks к реальным use cases. Затем повторить
unit, MockMvc, PostgreSQL integration и negative tests в CI.

# Контекст для ИИ-команды

## Фактическая база

Проект — Java 17 / Spring Boot 3.4.5. Реализованы Spring Boot-каркас,
BCrypt, JWT/refresh/TOTP/RBAC/ABAC/QR/assignment security services, базовый
`SecurityFilterChain`, Flyway baseline, refresh-token migration, Thymeleaf UI
и CI workflow. `mvn clean verify` проходит: 67 тестов без failures/errors.
REST API `/api/v1`, identity/academic domain model и сквозной auth flow пока
отсутствуют. Frontend вызывает будущие routes и не доказывает их существование.

Архитектурный блокер duplicate `PasswordConfig` устранён; `mvn clean verify`
проходит. Следующий блокер — отсутствие domain/auth backend и реальных REST
controllers, которые должны подключить уже созданные security services.

## Общие правила для любого агента

- Сначала читать README, этот файл, ARCHITECTURE, API, `STATUS_REPORT.txt`, `pom.xml` и `git diff`.
- Различать `IMPLEMENTED`, `SCAFFOLD`, `CONTRACT`, `NOT IMPLEMENTED`.
- Не менять чужие незакоммиченные файлы и не добавлять секреты.
- Сервер авторизации важнее client-side role checks.
- После изменения запускать релевантные тесты; готовность подтверждать только зелёной проверкой.

## Prompt: Team Lead

Проведи приемку текущего репозитория по фактическому коду. Устрани только архитектурные противоречия, начиная с duplicate `passwordEncoder`, затем зафиксируй пакетные границы, DTO, миграции, порядок backend-работ и integration gates. Не объявляй routes из `docs/API.md` реализованными до появления контроллера, теста и успешного `mvn clean verify`. Раздели задачи Backend, Security/QA и Frontend.

## Prompt: Backend Developer

Работай по `docs/ARCHITECTURE.md` и `docs/API.md`. Сначала исправь загрузку context. Затем добавляй identity/access entity, repositories, migrations, DTO и services. Реализуй register/login/JWT/refresh/logout, MFA, RBAC/ABAC, lockout, rate limiting и audit. После этого — lessons, QR one-time validation, syllabi, assignments, submissions, reviews и grades. Каждую permission, ownership, deadline и QR-проверку выполняй на сервере. На каждый блок добавляй тесты и миграцию; не делай frontend.

## Prompt: Cybersecurity / QA

Составь threat model и security test plan для фактической реализации. Проверяй BCrypt, JWT, MFA, CSRF, RBAC/ABAC, ownership, rate limiting, lockout, upload limits, deadline и immutable audit. Обязательно добавь negative tests для expired/reused/tampered/foreign-group QR, чужих оценок, late submission и oversized/forbidden files. Проверяй чистую PostgreSQL и полный Maven gate.

## Prompt: Frontend Developer

Используй существующий Thymeleaf UI, `api.js` и QR camera helper. Не имитируй отсутствующий backend и не дублируй server authorization. После появления реальных controllers сверь payloads с `docs/API.md`, обработай 401/403/409/422/413, loading/empty/error states и проверь login/register/MFA, QR, submissions, reviews и grades end-to-end.

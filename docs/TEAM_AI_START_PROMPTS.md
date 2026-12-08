# Контекст для ИИ-команды

## Фактическая база

Проект — Java 17 / Spring Boot 3.4.5. Есть security service layer, identity и
часть academic entities/migrations, CRUD services, UI и CI workflow.
Контроллеры auth/users/roles объявлены, но `AuthService` пока только interface.
Audit endpoint и persistent audit/login-attempt таблицы добавлены, но их
запись не подключена к бизнес-сценариям. JWT filter, полный API flow и
academic/attendance endpoints отсутствуют.

По проверке 2026-12-08 package/import mismatch исправлены локально, а
конфликт двух Spring beans `roleService` разведен. Компиляция проходит, но
ApplicationContext не загружается из-за отсутствующего bean `AuthService`;
`mvn clean verify` не проходит. Не утверждать, что tests/CI зелёные, до
повторного полного gate.

## Общие правила для любого агента

- Сначала читать README, этот файл, ARCHITECTURE, API, `STATUS_REPORT.txt`, `pom.xml` и `git diff`.
- Различать `IMPLEMENTED`, `SCAFFOLD`, `CONTRACT`, `NOT IMPLEMENTED`.
- Не менять чужие незакоммиченные файлы и не добавлять секреты.
- Сервер авторизации важнее client-side role checks.
- После изменения запускать релевантные тесты; готовность подтверждать только зелёной проверкой.

## Prompt: Team Lead

Проведи приемку текущего репозитория по фактическому коду. Устраняй
архитектурные противоречия хирургически, фиксируй пакетные границы, DTO,
миграции, порядок backend-работ и integration gates. Различай объявленные
routes и работающие сценарии: требуются реализация service, тест и успешный
`mvn clean verify`. Раздели задачи Backend, Security/QA и Frontend.

## Prompt: Backend Developer

Работай по `docs/ARCHITECTURE.md` и `docs/API.md`. Не дублируй существующие
user/role/organization entities и migrations. Сначала согласуй два разных role
enum; затем реализуй AuthService, persistent MFA challenge/secret и JWT API
security flow, включая публичные/защищённые routes. После этого — lessons,
одноразовую QR attendance, syllabi, assignments, submissions, reviews и
grades. Каждую permission, ownership, deadline и QR-проверку выполняй на
сервере. На каждый блок добавляй тесты и migration; не делай frontend.

## Prompt: Cybersecurity / QA

Составь threat model и security test plan для фактической реализации. Проверяй BCrypt, JWT, MFA, CSRF, RBAC/ABAC, ownership, rate limiting, lockout, upload limits, deadline и immutable audit. Обязательно добавь negative tests для expired/reused/tampered/foreign-group QR, чужих оценок, late submission и oversized/forbidden files. Проверяй чистую PostgreSQL и полный Maven gate.

## Prompt: Frontend Developer

Используй существующий Thymeleaf UI, `api.js` и QR camera helper. Не имитируй
отсутствующий backend и не дублируй server authorization. Согласуй с Team Lead
фактический `/api/...` vs целевой `/api/v1/...` base path. После реализации
сервисов и тестов сверь payloads с `docs/API.md`, обработай
401/403/409/422/413, loading/empty/error states и проверь auth, QR,
submissions, reviews и grades end-to-end.

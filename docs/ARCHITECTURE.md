# Архитектура IAM Platform

## 1. Фактическое состояние

Сейчас приложение — один Spring Boot-модуль с Thymeleaf web UI и частичным
security service layer. В коде появились JWT, refresh-token, TOTP, RBAC/ABAC,
rate-limit, lockout, QR и assignment security services, но нет auth REST
controllers, полноценной identity/academic domain model или DTO.

Реализовано:

- `IamApplication` и Maven build на Java 17 / Spring Boot 3.4.5.
- `SecurityConfig`: CSRF cookie, form login, logout, публичные static/health/auth web routes, authentication для остальных web routes.
- `PasswordService` и BCrypt encoder cost 12.
- `WebController` и HTML-шаблоны для auth, student, teacher, admin.
- `V1__baseline.sql` с технической таблицей `schema_version_marker`.
- GitHub Actions workflow `.github/workflows/maven-verify.yml` с JDK 17 и
  `mvn clean verify` для `main`/`develop`.
- `V2__refresh_tokens.sql`, `RefreshToken` и `RefreshTokenRepository` для
  хранения refresh token hash.
- Security unit-тесты: 67 тестов проходят без failures/errors.

Не реализовано:

- identity/academic предметная БД и миграции (кроме refresh_tokens);
- auth REST и JWT filter; JWT/refresh/TOTP пока представлены сервисами без
  сквозного endpoint flow;
- server-side RBAC/ABAC, rate limit, lockout и audit пока не подключены к
  HTTP-фильтрам и persistent domain model;
- academic, attendance, submission, review и grade services;
- единая JSON-ошибка и integration/security tests;
- CI workflow.

## 2. Целевая граница модулей

```text
web (Thymeleaf pages + REST controllers)
  -> application (use cases, transactions, DTO)
      -> domain (entities, policies, invariants)
          -> infrastructure (JPA repositories, Flyway, token providers)
```

Предлагаемые bounded contexts: `identity` (users/profile/organization), `access` (roles/permissions/policies), `academic` (courses/lessons/syllabi/assignments), `attendance` (QR sessions/records) и `audit` (append-only events).

Контроллеры не должны содержать бизнес-правила или доверять роли, времени и ownership из браузера.

## 3. Обязательные серверные инварианты

- Пароль хранится только как BCrypt hash.
- JWT access короткоживущий; refresh хранится/отзывается сервером и ротируется.
- MFA challenge одноразовый и ограничен по времени.
- Доступ проверяется на сервере по user, role, permission и scope.
- QR session короткоживущая и одноразовая; проверяются подпись/хэш, срок, lesson, group и повторное использование.
- Студент не может менять чужие submissions/grades/attendance; преподаватель работает только со своими courses/groups.
- Grade update создаёт immutable audit/history record с обязательной причиной.
- Upload ограничивается размером, MIME/расширением и безопасным именем; файл не исполняется.

## 4. Исправленный архитектурный блокер

Дублирование `PasswordConfig` устранено: оставлена одна конфигурация
`com.iam.platform.config.PasswordConfig`. После исправления `mvn test`
проходит, включая загрузку Spring ApplicationContext. При этом Spring всё ещё
создаёт development-only generated password, потому что собственного
`UserDetailsService`/auth backend пока нет; это нельзя считать production-ready
аутентификацией.

## 5. Порядок реализации

1. Создать identity/access entity, repositories, migrations и DTO.
2. Реализовать register/login/logout/refresh и JWT filter поверх готовых
   security services.
3. Подключить MFA, RBAC/ABAC, lockout, rate limiting и audit к API.
4. Реализовать academic/attendance/grade use cases и контроллеры.
5. Добавить persistence/integration/negative tests и проверить PostgreSQL.
6. Подключить frontend к фактическим response DTO; затем провести end-to-end.

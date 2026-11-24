# Архитектура IAM Platform

## 1. Фактическое состояние

Сейчас приложение — один Spring Boot-модуль с Thymeleaf web UI. В коде есть пакеты `config`, `security` и `web`, но нет domain/application/infrastructure слоёв, JPA entity, repository, REST controller или DTO.

Реализовано:

- `IamApplication` и Maven build на Java 17 / Spring Boot 3.4.5.
- `SecurityConfig`: CSRF cookie, form login, logout, публичные static/health/auth web routes, authentication для остальных web routes.
- `PasswordService` и BCrypt encoder cost 12.
- `WebController` и HTML-шаблоны для auth, student, teacher, admin.
- `V1__baseline.sql` с технической таблицей `schema_version_marker`.
- GitHub Actions workflow `.github/workflows/maven-verify.yml` с JDK 17 и
  `mvn clean verify` для `main`/`develop`.

Не реализовано:

- предметная БД и миграции;
- auth REST, JWT access/refresh, MFA/TOTP, rotation/revocation;
- server-side RBAC/ABAC, rate limit, lockout и audit;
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

1. Устранить duplicate bean и добавить regression check.
2. Создать identity/access entity, repositories, migrations и DTO.
3. Реализовать register/login/logout/refresh и JWT filter.
4. Добавить MFA, RBAC/ABAC, lockout, rate limiting и audit.
5. Реализовать academic/attendance/grade use cases и контроллеры.
6. Добавить security/integration/negative tests и CI.
7. Подключить frontend к фактическим response DTO; затем провести end-to-end.

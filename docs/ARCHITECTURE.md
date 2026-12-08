# Архитектура IAM Platform

## 1. Фактическое состояние

Приложение — один Spring Boot-модуль (Java 17, Spring Boot 3.4.5) с Thymeleaf
UI, JPA/Flyway и частичным REST/security слоем. Это описание отражает код на
2026-12-08; проект пока не проходит интеграционный gate и не готов к выпуску.

Реализовано в коде:

- Конфигурация Maven, PostgreSQL, H2 для тестов, Flyway и GitHub Actions
  (`.github/workflows/maven-verify.yml`).
- Entity/repository и миграции для users, roles, user_roles, faculties,
  departments, student_groups, courses, profiles и refresh_tokens.
- Сервисные операции для users/roles/user_roles и базовые операции для
  университетских справочников.
- Контроллеры users, roles, user-role mappings; `UserController` преобразует
  пользователя в `UserResponse`.
- Security service layer для BCrypt, JWT, refresh token, TOTP, RBAC/ABAC,
  rate-limit, lockout и QR/assignment checks.
- Есть persistent audit entity/table/service/API и persistent login-attempt
  entity/service. Запись audit и lockout пока не подключена к реальным auth и
  бизнес-сценариям.
- Есть две несовместимые role-модели: `com.iam.platform.Role` для ролей
  университета и `com.iam.platform.security.Role` с `STUDENT/TEACHER/ADMIN`.
  Первая не содержит `STUDENT`; политика доступа не покрывает полный список
  ролей из bible.
- AuthController и DTO объявлены, но `AuthService` существует только как
  интерфейс; реализация отсутствует.
- Thymeleaf-страницы и frontend helper-ы существуют, но не подтверждены
  end-to-end с backend.

Не считать работающим endpoint только по наличию mapping: контекст приложения
сейчас не загружается из-за отсутствующей реализации `AuthService`.

## 2. Пакеты и границы

```text
com.iam.platform
  controller  HTTP adapters
  dto         request/response models
  service     application services/use cases
  entity      JPA entities
  repository  persistence interfaces
  security    security configuration and policies
  exception   API error handling
  web         Thymeleaf page controllers
```

Публичный контроллер делегирует use case сервису; entity не является публичным
API-контрактом. Авторизация, ownership, deadlines и валидация выполняются на
сервере, а не только в интерфейсе.

## 3. Обязательные инварианты целевой системы

- Пароль хранится только как BCrypt hash.
- JWT access token проверяется серверным фильтром; refresh token хранится в
  hash-виде, ротируется и отзывается.
- MFA challenge одноразовый и ограничен по времени.
- Доступ определяется сервером по user, role, permission и scope.
- QR attendance проверяет подпись, срок, занятие, группу, пользователя и
  повторное использование.
- Оценка и аудит имеют persistent history; изменение оценки требует причины.
- Upload проверяет размер, тип и безопасное имя файла.

Это требования к будущей реализации, а не утверждение, что все инварианты уже
подключены к HTTP/API.

## 4. Текущий интеграционный gate

Локальная ветка была fast-forward-обновлена до `origin/main`. Затем сервисы
перемещены в пакетный каталог `com/iam/platform/service`, импорты entity
сведены к `com.iam.platform.entity`, а bean управления ролями получил отдельное
имя, чтобы не конфликтовать с security `RoleService`.

Компиляция проходит. Targeted `AuditControllerSecurityTest` проверяет, что
auditor имеет доступ, а student получает 403; для этого включён method
security и обработчик `AccessDeniedException` возвращает 403 вместо 500.
`IamApplicationTests.contextLoads` всё ещё падает: Spring не находит bean
`com.iam.platform.service.AuthService`, который сейчас только интерфейс.
Полный `mvn clean verify` остаётся красным, поэтому release/final acceptance
заблокированы.

## 5. Следующие gates и ответственные роли

1. **Backend:** реализовать AuthService, persistent MFA secret/challenge,
   JWT API authentication filter и согласованные публичные/защищённые маршруты.
   Сейчас `/api/auth/**` не разрешены анонимно в `SecurityConfig`.
2. **Team Lead + Backend:** выбрать единую role-модель, устранить расхождение
   двух enum и зафиксировать mapping роль → permission/scope до интеграции RBAC.
3. **Backend:** подключить persistent account lockout и audit к auth/business
   operations; завершить lessons, attendance, syllabi, assignments, submissions,
   reviews, grades и серверные правила доступа.
4. **Security/QA:** добавить MockMvc и PostgreSQL/Flyway integration tests,
   negative tests и повторить полный Maven gate.
5. **Frontend:** сверить реальные маршруты/payloads, затем пройти E2E auth и
   академических сценариев.
6. **Team Lead:** принять результаты только после успешного `mvn clean verify`,
   чистого PostgreSQL migration run и подтверждения согласованного API-контракта.

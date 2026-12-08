# API-контракт и фактические маршруты

## Статус

Проверено 2026-12-08. Маршруты ниже объявлены в контроллерах, но API сейчас
нельзя считать рабочим: контекст приложения не загружается, поскольку
`AuthService` не имеет реализации. Ожидаемый base path `/api/v1` пока не
совпадает с существующими mappings. Сначала согласовать версионирование, затем
синхронизировать контроллеры и frontend.

## Объявлено в коде (не подтверждено end-to-end)

| Method | Path | Контроллер | Статус |
|---|---|---|---|
| POST | `/api/auth/register` | `AuthController` | Mapping есть; реализация `AuthService` отсутствует |
| POST | `/api/auth/login` | `AuthController` | Mapping есть; реализация `AuthService` отсутствует |
| POST | `/api/auth/mfa/setup` | `AuthController` | Mapping есть; сервис отсутствует |
| POST | `/api/auth/mfa/verify` | `AuthController` | Mapping есть; сервис отсутствует |
| POST | `/api/auth/refresh` | `AuthController` | Mapping есть; сервис отсутствует |
| POST | `/api/auth/logout` | `AuthController` | Mapping есть; сервис отсутствует |
| GET | `/api/users` | `UserController` | Реализован вызов сервиса и response DTO |
| GET | `/api/users/{id}` | `UserController` | Реализован вызов сервиса и response DTO |
| GET/POST/DELETE | `/api/roles`, `/api/roles/{id}` | `RoleController` | Частичный CRUD; нет API contract tests |
| GET/POST/DELETE | `/api/users/{userId}/roles` и `/{roleName}` | `UserRoleController` | Частичное назначение ролей; нет API contract tests |
| GET | `/api/audit`, `/api/audit/user/{username}`, `/api/audit/action/{action}` | `AuditController` | Persistent service/table есть; требует `ROLE_SYSTEM_ADMIN` или `ROLE_AUDITOR`; нет полного app-context/E2E gate |

Наличие таблицы выше означает наличие route declaration, а не подтверждённую
доступность во время запуска.

`SecurityConfig` пока не разрешает анонимный доступ к `/api/auth/**`, а JWT
authentication filter отсутствует. Поэтому даже после добавления сервиса
нужно отдельно подключить эти mappings к API security chain.

Текущий frontend-клиент использует `/api`, чтобы обращаться к уже объявленным
mapping-ам. `/api/v1` остается целевым, но еще не подключенным префиксом.
Изменяющие запросы передают CSRF-токен из `XSRF-TOKEN` cookie или Thymeleaf
hidden field.

## Ещё не реализовано

`GET /me`; user create/update/delete и role-permission update APIs; lessons,
attendance QR scan, syllabi, assignments, submissions, reviews и grades API.
Для них
описанные ниже пути остаются целевым контрактом, а не работающими endpoint-ами.

## Целевой контракт

- Base path: `/api/v1`; JSON request/response.
- Bearer access token принимается только после реализации JWT filter.
- `401` — отсутствует/истёкшая аутентификация; `403` — недостаточная
  permission/scope; `409` — конфликт; `422` — validation error;
  `413` — файл превышает лимит.
- QR scan проверяет подпись, срок, занятие, группу, пользователя и повтор.
- Frontend сообщает об успехе только после успешного ответа backend.

Целевые, но еще не реализованные frontend routes:

- `GET/PATCH /me`, `GET /me/grades`.
- `GET/POST /courses`, `GET /groups`.
- `GET/POST /lessons`, `POST /attendance/scan`.
- `POST /lessons/{id}/attendance-qr` и `POST /lessons/{id}/attendance-qr/revoke`.
- `GET/POST /syllabi`, `PATCH /syllabi/{id}`.
- `GET/POST /assignments`, `GET/POST /assignments/{id}/submissions`.
- `GET /submissions?status=SUBMITTED`, `POST /submissions/{id}/reviews`.
- `GET /grades`.

Эти пути описывают потребности UI, а не работающие серверные endpoint-ы.
Формы создания задания и отправки работы используют `multipart/form-data`
с полями `file` (необязательно), текстом и метаданными; максимальный размер
файла в UI ограничен 10 МБ. Создание/изменение силлабуса и проверка работы
используют JSON.
Форма проверки отправляет `score`, `feedback` и `status`; backend должен
проверять полномочия преподавателя, дисциплину, группу, дедлайн и допустимый
диапазон оценки.

## Фактический JSON ошибки

`GlobalExceptionHandler` сейчас формирует `timestamp`, `status`, `error`,
`message`, `path` и `validationErrors`. Согласованный выше контракт ожидает
поле `code`; это расхождение нужно устранить до frontend-интеграции.

## RBAC contract blocker

В коде есть два разных enum `Role`: университетский каталог и security policy
используют разные значения. До интеграции защищённых маршрутов нужно
зафиксировать единый каталог и явное соответствие ролей permissions/scopes.
Дополнительно, текущий доменный `Role` не содержит `STUDENT`, хотя UI и
security enum предусматривают студенческий интерфейс. `AuditController`
разрешает `ROLE_SYSTEM_ADMIN` и `ROLE_AUDITOR`, но не `ROLE_SECURITY_ADMIN`,
несмотря на целевое требование bible.

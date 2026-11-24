# API-контракт

## Статус документа

Этот файл фиксирует согласованный контракт и ожидаемые маршруты. После merge
ветки security появились сервисы JWT/refresh/TOTP/RBAC/ABAC, но backend
controllers и DTO для этих маршрутов всё ещё отсутствуют. Таблицы ниже —
`CONTRACT`, а не список уже работающих endpoint-ов.

## Общие правила

- Base path: `/api/v1`.
- JSON: `Content-Type: application/json`.
- Аутентификация: `Authorization: Bearer <accessToken>` после реализации JWT.
- Ошибка должна иметь форму:

```json
{
  "timestamp": "2026-11-24T12:00:00Z",
  "status": 403,
  "code": "FORBIDDEN",
  "message": "Недостаточно прав",
  "path": "/api/v1/grades/1"
}
```

Текущий frontend уже умеет читать `code`, `message`, `status`; сервер пока эту форму не выдаёт.

## Auth и identity — CONTRACT, backend отсутствует

| Method | Path | Назначение |
|---|---|---|
| POST | `/auth/register` | Создание пользователя, validation, BCrypt |
| POST | `/auth/login` | Проверка credentials; ответ token или MFA challenge |
| POST | `/auth/mfa/setup` | Настройка TOTP |
| POST | `/auth/mfa/verify` | Завершение MFA challenge и выдача токенов |
| POST | `/auth/refresh` | Rotation refresh token |
| POST | `/auth/logout` | Revocation refresh/session |
| GET | `/me` | Текущий профиль и permissions |
| GET/PATCH | `/users`, `/users/{id}` | Admin user management |
| GET/POST/PATCH | `/roles`, `/roles/{id}` | Role/permission management |

## Academic и attendance — CONTRACT, backend отсутствует

| Area | Routes |
|---|---|
| Lessons | `GET/POST /lessons`, `GET/PATCH /lessons/{id}` |
| QR | `POST /lessons/{id}/attendance-qr`, `POST /lessons/{id}/attendance-qr/revoke`, `POST /attendance/scan` |
| Syllabi | `GET/POST/PATCH /syllabi`, `GET /syllabi/{id}` |
| Assignments | `GET/POST/PATCH /assignments`, `GET /assignments/{id}` |
| Submissions | `GET/POST /assignments/{id}/submissions`, `PATCH /submissions/{id}` |
| Reviews | `GET /submissions?status=SUBMITTED`, `POST /submissions/{id}/review` |
| Grades | `GET /grades`, `POST/PATCH /grades/{id}` |
| Audit | `GET /audit` |

## Контрактные правила

- `401 UNAUTHORIZED`: нет или просрочен access token.
- `403 FORBIDDEN`: identity authenticated, но permission/scope не подходит.
- `409 CONFLICT`: duplicate registration, reused QR, conflicting update.
- `422 VALIDATION_ERROR`: входные данные невалидны.
- `413 FILE_TOO_LARGE`: файл превышает лимит.
- Frontend не объявляет успех до ответа сервера.
- `POST /attendance/scan` обязан проверять token expiry, signature/hash, lesson, group, student и idempotency.

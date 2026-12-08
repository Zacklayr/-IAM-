# Демонстрационные аккаунты IAM Platform

## Запуск

PostgreSQL сейчас не запущен в локальной среде, поэтому демонстрация запускается на встроенной H2-базе:

```powershell
$env:SPRING_PROFILES_ACTIVE="test"
mvn spring-boot:run
```

Адреса:

- Приложение: http://127.0.0.1:8080
- Вход: http://127.0.0.1:8080/auth/login
- Health: http://127.0.0.1:8080/actuator/health

Демо-данные создаются автоматически при старте профиля `test` или `local`. Повторный старт не создаёт дубликаты пользователей, ролей и академических записей.

## Аккаунты

| Роль | Логин | Пароль | Куда переходит после входа |
|---|---|---|---|
| Студент | `student` | `Demo1234` | `/student/dashboard` |
| Студент | `student2` | `Demo1234` | `/student/dashboard` |
| Преподаватель | `teacher` | `Demo1234` | `/teacher/dashboard` |
| Системный администратор | `admin` | `Demo1234` | `/admin/dashboard` |
| Аудитор | `auditor` | `Demo1234` | `/dashboard/role` |

Новая учётная запись через `/auth/register` всегда получает роль `ROLE_STUDENT`. Для получения роли преподавателя используйте демо-аккаунт `teacher` или назначьте роль через backend/API администратором.

## Что уже наполнено демо-базой

- 5 пользователей с ролью: студент, второй студент, преподаватель, администратор, аудитор.
- Факультет информационных технологий.
- Кафедра программной инженерии.
- Учебная группа `SE-24-01`.
- Дисциплина `IAM-101`.
- Одно занятие с аудиториями.
- Посещаемость обоих студентов.
- Публикация силлабуса.
- Демо-задание с дедлайном.
- Отправка работы студента.
- Оценка студента `92.50` и история выставления.

## Полный сценарий защиты

1. Откройте http://127.0.0.1:8080/auth/login.
2. Войдите как `student / Demo1234`.
3. Покажите `/student/dashboard`, `/student/assignments`, `/student/grades`, `/student/syllabi`.
4. Выйдите через кнопку «Выйти».
5. Войдите как `teacher / Demo1234`.
6. Покажите `/teacher/dashboard`, `/teacher/lessons`, `/teacher/assignments`, `/teacher/reviews`, `/teacher/grades`.
7. Войдите как `admin / Demo1234`.
8. Покажите `/admin/dashboard`, `/admin/users`, `/admin/roles`, `/admin/audit`.
9. Войдите как `auditor / Demo1234`.
10. Покажите общий dashboard роли и доступ к audit API.

## Проверка с API

```powershell
$body = '{"username":"teacher","password":"Demo1234"}'
$session = Invoke-RestMethod `
  -Uri "http://127.0.0.1:8080/api/auth/login" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body `
  -SessionVariable iam

$headers = @{ Authorization = "Bearer $($session.accessToken)" }

Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/users/me" -Headers $headers
Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/lessons" -Headers $headers
Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/assignments" -Headers $headers
Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/syllabi" -Headers $headers
```

## Реализовано и не реализовано

Реализованы:

- Регистрация, login, JWT, refresh/logout и server session.
- MFA service и MFA setup endpoints.
- Users, roles и назначения ролей.
- Lessons, attendance, QR API, syllabi, assignments, submissions, reviews и grades.
- Audit и account-lockout service/persistence.
- Thymeleaf dashboards для student, teacher, admin и generic role dashboard.

Ограничения демонстрации:

- Local/PostgreSQL requires an external PostgreSQL server on `localhost:5432`.
- H2 is used for local full-stack demonstration and does not prove PostgreSQL-specific migration compatibility.
- Profile endpoint still has no dedicated PATCH `/api/v1/me` implementation.
- Some administration dashboards show presentation shells rather than every planned report.
- QR value is single-use in service memory for some runtime flows; the intended full persistent QR lifecycle should use database-backed tokens.

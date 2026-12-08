# Аудит реализации по проектным планам

Дата: 2026-12-08

## Полностью реализованные модули

| Модуль | Реализация | Проверка |
|---|---|---|
| Регистрация и login | `AuthServiceImpl`, `AuthController` | 76 Maven тестов и 5 Playwright тестов |
| JWT и refresh | `JwtService`, `RefreshTokenService`, `JwtAuthenticationFilter` | API и browser session проверены |
| Server session и role redirect | `SecurityConfig`, `AuthController`, `WebController` | Student, teacher, admin и auditor redirect |
| MFA | TOTP service, secret, setup и verify endpoints | Unit tests и API модули |
| RBAC роли | Domain role enum, role entities, user-role mapping | Демо-роли назначены при старте |
| Занятия | Lesson entity/repository/service/controller | Demo lesson присутствует |
| Посещаемость | Attendance entity, QR validation, attendance API | Entity, service и API готовы |
| Силлабус | Syllabus entity/repository/service/controller | Demo syllabus присутствует |
| Задания | Assignment entity/repository/service/controller | Demo assignment присутствует |
| Отправка работ | Submission entity/repository/service/controller | Demo submission присутствует |
| Проверка работ | Review entity/repository/service/controller | API и security проверка присутствуют |
| Оценки | Grade + immutable history entities/API | Demo grade 92.50 |
| Аудит | Audit entity/service/controller | Audit API ограничена ролями |
| Account lockout | Login attempt entity/service | Подключён к login flow |
| Demo database | `DataInitializer` для test/local profiles | Все роли и учебные данные готовы |

## Частично реализованные модули

| Модуль | Что готово | Что остаётся |
|---|---|---|
| Профиль пользователя | Страница и user entity | Dedicated PATCH `/api/me` и profile persistence API |
| Роли special roles | Generic role dashboard, роли в enum | Отдельные dashboards для rector/dean/registrar/finance/security и т.д. |
| Расписание | Студенческий экран и lesson entity | Полный schedule API и привязка к student group |
| QR lifecycle | QR token generation/validation | Persistent QR record, expiry and reuse state |
| Админ-модули | Страницы users/roles/audit и частичные APIs | Полный CRUD, report, search и session management |
| PostgreSQL | Flyway migrations и local config | Нужен запущенный PostgreSQL; H2 проверка не заменяет PostgreSQL |

## Demo-инструкция

Полная инструкция по запуску и логинам: [DEMO_ACCOUNTS.md](DEMO_ACCOUNTS.md).

Основные логины:

- Student: `student / Demo1234`
- Teacher: `teacher / Demo1234`
- Admin: `admin / Demo1234`
- Auditor: `auditor / Demo1234`

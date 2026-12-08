# Локальная разработка

## Требования

- JDK 17+
- Maven 3.9+
- Docker Desktop

## Запуск PostgreSQL

```powershell
docker compose up -d postgres
```

Параметры по умолчанию находятся в `docker-compose.yml` и рассчитаны только на локальную разработку. Для другого окружения задайте `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. Для non-test запуска обязательно задайте `JWT_SECRET` длиной не менее 32 байт; секрет нельзя коммитить.

## Сборка и запуск

```powershell
mvn clean verify
mvn spring-boot:run
```

Приложение слушает `${PORT:8080}`. Health: `/actuator/health`.

## Профили

`application.yml` включает `local` по умолчанию. Local использует PostgreSQL и `ddl-auto: validate`; schema должна создаваться Flyway. Test использует H2, `create-drop` и отключённый Flyway.

## Текущее подтверждённое поведение

- Java-компиляция проходит после согласования package names для сервисов и
  entity.
- `mvn clean verify` сейчас не проходит: Spring ApplicationContext не может
  создать `AuthController`, поскольку реализация `AuthService` отсутствует.
- Последний полный прогон: 69 tests, 0 failures, 6 errors; шесть ошибок
  вызваны одним отсутствующим bean `AuthService` и повторным использованием
  не загрузившегося context.
- Последний точечный запуск `mvn -Dtest=IamApplicationTests test` подтвердил
  именно этот блокер.
- `mvn -Dtest=AuditControllerSecurityTest test` проходит: 2 tests, 0 errors;
  проверяет 200 для аудитора и 403 для студента.
- Security unit tests существуют, но полный набор нельзя считать зелёным,
  пока context test и связанные SpringBootTest не проходят.
- Наличие auth endpoint mappings не означает доступный login: JWT filter и
  backend service flow ещё не завершены.
- Для non-test запуска нужен `JWT_SECRET`; local profile также требует
  PostgreSQL и применённых Flyway migrations.

## Правила изменений

1. Сначала проверить `git diff` и сохранить чужие изменения.
2. Не считать UI, dependency или Markdown реализацией backend.
3. Для каждой entity добавлять versioned Flyway migration.
4. Для каждой функции добавлять unit/integration/security tests.
5. Перед merge запускать `mvn clean verify` и документировать результат.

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

- `mvn test` проходит: 6 тестов, 0 ошибок.
- `mvn clean verify` проходит: 67 тестов, 0 failures, 0 errors.
- `PasswordServiceTest` проверяет 9 сценариев BCrypt.
- `IamApplicationTests.contextLoads` загружает Spring ApplicationContext.
- Security tests покрывают JWT, refresh tokens, TOTP, RBAC/ABAC, QR,
  assignments, audit, rate limit и account lockout.
- В логах остаётся generated security password: это временная Spring Security
  development-конфигурация, а не реализованный IAM login.

## Правила изменений

1. Сначала проверить `git diff` и сохранить чужие изменения.
2. Не считать UI, dependency или Markdown реализацией backend.
3. Для каждой entity добавлять versioned Flyway migration.
4. Для каждой функции добавлять unit/integration/security tests.
5. Перед merge запускать `mvn clean verify` и документировать результат.

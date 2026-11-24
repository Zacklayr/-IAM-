# Локальная разработка

## Требования

- JDK 17+
- Maven 3.9+
- Docker Desktop

## Запуск PostgreSQL

```powershell
docker compose up -d postgres
```

Параметры по умолчанию находятся в `docker-compose.yml` и рассчитаны только на локальную разработку. Для другого окружения задайте `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

## Сборка и запуск

```powershell
mvn clean verify
mvn spring-boot:run
```

Приложение слушает `${PORT:8080}`. Health: `/actuator/health`.

## Профили

`application.yml` включает `local` по умолчанию. Local использует PostgreSQL и `ddl-auto: validate`; schema должна создаваться Flyway. Test использует H2, `create-drop` и отключённый Flyway.

## Текущее ожидаемое поведение

До исправления двух `PasswordConfig` контекстный `IamApplicationTests` падает на создании двух `passwordEncoder`. `PasswordServiceTest` изолирован и проверяет 5 сценариев BCrypt.

## Правила изменений

1. Сначала проверить `git diff` и сохранить чужие изменения.
2. Не считать UI, dependency или Markdown реализацией backend.
3. Для каждой entity добавлять versioned Flyway migration.
4. Для каждой функции добавлять unit/integration/security tests.
5. Перед merge запускать `mvn clean verify` и документировать результат.

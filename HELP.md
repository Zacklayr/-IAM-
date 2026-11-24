# IAM Platform: краткое руководство

Это не готовый production IAM, а текущий Spring Boot-каркас проекта. Перед изменениями прочитайте [README.md](README.md), [ARCHITECTURE.md](docs/ARCHITECTURE.md) и [API.md](docs/API.md).

## Запуск

Требования: JDK 17+, Maven 3.9+, Docker Desktop.

```powershell
docker compose up -d postgres
mvn clean verify
mvn spring-boot:run
```

Health endpoint: `GET http://localhost:8080/actuator/health`.

## Профили и конфигурация

Профиль по умолчанию — `local`. PostgreSQL берётся из `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; значения по умолчанию предназначены только для локального Docker Compose. В local-профиле Hibernate использует `ddl-auto: validate`, поэтому каждая JPA-модель должна иметь Flyway migration.

Тестовый профиль использует H2 и `create-drop`, Flyway отключён. Это пока не заменяет проверку на чистой PostgreSQL.

## Важное ограничение

Сейчас `/api/v1` вызывается frontend-кодом, но backend REST-контроллеров нет. Не добавляйте фиктивные успешные ответы. Сначала реализуйте контракт из [API.md](docs/API.md), затем проводите e2e-проверку.

## Проверка перед merge

- `mvn clean verify` должен завершаться успешно.
- Контекст Spring должен загружаться без дублирующихся bean.
- Для каждой новой функции нужны migration, validation, authorization и тесты.
- Секреты, JWT-ключи и реальные пароли не коммитятся.

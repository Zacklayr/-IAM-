# Development setup

## Requirements

- Java 17 or newer
- Maven 3.9 or newer
- Docker Desktop for PostgreSQL

## Start PostgreSQL

```powershell
docker compose up -d postgres
```

The local database uses:

- host: `localhost`
- port: `5432`
- database: `iam`
- username: `iam`
- password: `iam`

For another environment, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.

## Build and test

```powershell
mvn clean verify
```

## Start the application

```powershell
mvn spring-boot:run
```

Health endpoint:

```text
http://localhost:8080/actuator/health
```



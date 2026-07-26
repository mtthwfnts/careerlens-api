# CareerLens

CareerLens is a Career Intelligence Platform built with Java 17 and Spring Boot.

## Features

- Resume Analyzer
- ATS Score
- Resume Tailoring
- Job Description Intelligence
- Career Coach
- Application Tracker

## Technology

- Java 17
- Spring Boot 3.5
- PostgreSQL
- Spring Security
- JPA/Hibernate

## Local PostgreSQL Configuration

CareerLens uses PostgreSQL as its application datasource. The local development
configuration lives in `src/main/resources/application.yml` and can be overridden
with environment variables.

Default local values:

| Variable | Default |
| --- | --- |
| `DB_HOST` | `localhost` |
| `DB_PORT` | `5432` |
| `DB_NAME` | `careerlens` |
| `DB_USERNAME` | `careerlens` |
| `DB_PASSWORD` | `careerlens` |
| `SERVER_PORT` | `8080` |

Create the local PostgreSQL role and database if they do not already exist:

```sql
CREATE ROLE careerlens WITH LOGIN PASSWORD 'careerlens';
CREATE DATABASE careerlens;
GRANT CONNECT ON DATABASE careerlens TO careerlens;
\c careerlens
GRANT USAGE, CREATE ON SCHEMA public TO careerlens;
```

If PostgreSQL is already running and the database exists, verify connectivity:

```bash
pg_isready -h localhost -p 5432
psql "postgresql://careerlens:careerlens@localhost:5432/careerlens" -c "SELECT current_database(), current_user;"
```

## Docker PostgreSQL

PostgreSQL can also be started with Docker Compose. This starts only the database;
the Spring Boot application still runs locally.

Start PostgreSQL:

```bash
docker compose up -d
```

View PostgreSQL logs:

```bash
docker compose logs -f postgres
```

Stop PostgreSQL:

```bash
docker compose down
```

Stop PostgreSQL and remove the persistent database volume:

```bash
docker compose down -v
```

The Compose file uses the same local defaults as `application.yml`:

| Variable | Default |
| --- | --- |
| `DB_PORT` | `5432` |
| `DB_NAME` | `careerlens` |
| `DB_USERNAME` | `careerlens` |
| `DB_PASSWORD` | `careerlens` |

The `careerlens_postgres_data` volume keeps database files between container
restarts. The PostgreSQL container health check uses `pg_isready` to confirm the
database is accepting connections.

## Running The Application

Start the Spring Boot application:

```bash
./mvnw spring-boot:run
```

The application should start on port `8080` by default.

Run with development logging:

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

The `dev` profile enables application debug logging, Hibernate SQL logging, and
Hibernate bind parameter logging.

## Logging

CareerLens uses SLF4J with Logback through Spring Boot. The default logging
configuration keeps root, application, Spring Security, and Flyway logs at
`INFO`. The console pattern includes timestamp, level, application name, thread,
logger, and message.

Development-only logging lives in `application-dev.yml` so verbose SQL output is
available locally without becoming the default runtime behavior.

## Health Check

Spring Boot Actuator exposes health, info, and metrics endpoints for development.

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/health/liveness
curl http://localhost:8080/actuator/health/readiness
curl http://localhost:8080/actuator/info
curl http://localhost:8080/actuator/metrics
```

Expected development response:

```json
{
  "status": "UP"
}
```

With health details enabled locally, the response may also include component
details such as `db` and `diskSpace`.

Liveness indicates whether the application process is running correctly.
Readiness indicates whether the application is ready to receive traffic. The
database health indicator confirms PostgreSQL connectivity through the configured
datasource.

## Database Migrations

CareerLens uses Flyway for versioned database migrations. Migration scripts live
in `src/main/resources/db/migration` and run automatically during application
startup before JPA initialization.

The first migration is:

```text
V1__initial_schema.sql
```

This migration intentionally does not create application tables yet. It verifies
that Flyway is configured and can create its schema history table successfully.

Flyway migration naming convention:

```text
V<version>__<description>.sql
```

Examples:

```text
V2__create_users_table.sql
V3__add_resume_table.sql
```

## Error Responses

CareerLens uses a global exception handler to return consistent JSON errors from
REST APIs.

Standard error response:

```json
{
  "timestamp": "2026-07-19T08:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/example"
}
```

Handled exception types:

| Exception | HTTP status |
| --- | --- |
| `ValidationException` | `400 Bad Request` |
| `IllegalArgumentException` | `400 Bad Request` |
| `RuntimeException` | `500 Internal Server Error` |

`@ControllerAdvice` centralizes exception handling across controllers so each
future API does not need to duplicate error response logic. `@ResponseStatus` can
be useful for simple static mappings, but this project uses `ResponseEntity` in
the global handler so status codes and response bodies stay explicit.

## OpenAPI And Swagger

CareerLens uses Springdoc OpenAPI to generate API documentation.

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/api-docs
```

The OpenAPI metadata is configured with:

| Field | Value |
| --- | --- |
| Title | `CareerLens API` |
| Description | `AI-powered career intelligence platform backend API` |
| Version | `0.0.1` |

Future REST APIs should use OpenAPI annotations such as `@Operation`, `@Tag`,
`@Parameter`, and `@Schema` when the generated defaults are not descriptive
enough. Keep documentation close to controller request/response contracts.

## Continuous Integration

Backend CI is configured in `.github/workflows/backend.yml`.

The workflow runs on pushes and pull requests targeting `main` or `develop`.

Pipeline steps:

1. Check out the repository.
2. Set up Java 17 with the Temurin distribution.
3. Cache Maven dependencies.
4. Start a PostgreSQL 17 service container.
5. Run tests with `./mvnw -B test`.
6. Build the application with `./mvnw -B -DskipTests package`.

The CI PostgreSQL service uses the same database defaults as local development:
`careerlens` database, `careerlens` username, and `careerlens` password.

## Expected Startup Indicators

Successful startup should include log lines similar to:

```text
Flyway Community Edition ...
Successfully validated 1 migration
Creating Schema History table "public"."flyway_schema_history" ...
Successfully applied 1 migration
Bootstrapping Spring Data JPA repositories in DEFAULT mode.
Finished Spring Data repository scanning ... Found 0 JPA repository interfaces.
CareerLensHikariPool - Starting...
CareerLensHikariPool - Start completed.
Initialized JPA EntityManagerFactory for persistence unit 'default'
Tomcat started on port 8080
Started CareerlensApiApplication
```

## Production Notes

Flyway should be the source of truth for production schema changes. Hibernate
schema generation should not update production databases automatically because it
can change the schema at application startup without a reviewed, versioned
migration. Keep Hibernate schema handling set to `validate` or `none` and evolve
the schema through explicit Flyway migrations.

Production deployments should also disable SQL bind parameter logging, avoid
showing detailed health information publicly, tune HikariCP based on real load,
and provide database credentials through managed secrets.

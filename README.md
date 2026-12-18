# AI Articulation Coach Backend

Spring Boot API foundation for the AI Articulation Coach proof of concept. This repository is the backend home for shared architecture and backend capabilities. The frontend is maintained separately.

## Repository responsibilities

- Backend scope includes project foundation, authentication and learner management, exercise and session management, Tavus integration, transcript and assessment, and testing/evaluation.
- The frontend repository owns the learner experience and mobile feasibility.
- Testing/evaluation includes cross-repository integration testing of the learner journey.
- The recording policy is off: do not request or persist conversation recordings.

## Technology stack

- Java 25 and Spring Boot 4.2.0
- Maven Wrapper
- PostgreSQL with Flyway migrations
- Spring Security, Actuator, and springdoc-openapi
- Tavus and OpenAI provider credentials must remain on the backend when those integrations are implemented.

## Architecture

- `com.aiarticulationcoach.backend` is the application composition root.
- `modules`: feature-oriented modules. The current `health` module owns its HTTP API; future business capabilities should get their own module packages.
- `config`: application-wide configuration such as security and OpenAPI.
- `common.exception`: global RFC 9457 error handling and problem response construction.
- `common.web`: cross-cutting web infrastructure such as request correlation.
- Keep each module's API, application/service, domain, and persistence code inside that module rather than creating top-level controller/service/repository layers shared by every feature.
- `src/main/resources/db/migration`: versioned Flyway SQL migrations.
- PostgreSQL is accessed through Spring JDBC; there are no JPA entities or Hibernate schema-generation settings.

The Java package layout follows these boundaries:

```text
com.aiarticulationcoach.backend
├── modules
│   └── health
│       └── api
├── config
├── common
│   ├── exception
│   └── web
```

Add future capabilities (for example, `practice`, `user`, or `session`) as independent packages under `modules`. Keep their controllers, use cases, domain model, and persistence adapters inside that feature. Keep `common` limited to genuinely cross-cutting code; do not put feature business logic there.

HTTP Basic authentication protects application routes. Health, Swagger UI, and OpenAPI are public. Configure credentials with environment variables; replace the POC approach before production user authentication is needed.

## Prerequisites

- Docker Desktop (Windows/macOS) or Docker Engine with Docker Compose v2, with the daemon running; or GitHub Codespaces with the included Dev Container.
- Git.
- No host Java or Maven installation is needed. Development and runtime images provide Java 25, and Maven Wrapper provisions Maven inside that environment.

## Start locally

From the repository root, create a local environment file and replace the example values:

```powershell
Copy-Item .env.example .env
```

In Bash, use `cp .env.example .env`. The `.env` file is ignored by Git. The included values are placeholders, not production credentials.

Start PostgreSQL and the Spring Boot application:

```shell
docker compose up --build
```

Compose waits for PostgreSQL's health check before starting the application. The app container runs the Spring Boot `local` profile; Flyway applies migrations automatically. The application connects to PostgreSQL using the Compose service name `db`.

Useful URLs:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- Application and database health: <http://localhost:8080/health> (also available at <http://localhost:8080/actuator/health>)

Application routes require HTTP Basic credentials from `APP_USER` and `APP_PASSWORD` in `.env`. Health details are enabled only in the local profile.

Stop the containers with `Ctrl+C`, or run `docker compose down`. PostgreSQL data is kept in the `postgres-data` volume. To remove database data deliberately, run `docker compose down --volumes`.

## Development and tests

Open the repository in VS Code and choose **Reopen in Container**, or create a GitHub Codespace. The Dev Container uses Java 25 and the Compose PostgreSQL service; no host Java change is required.

Run integration tests and package the application inside the app container:

```shell
docker compose exec app bash ./mvnw --batch-mode verify
```

Tests use Testcontainers to start an isolated PostgreSQL 17 container and verify Spring startup, the Flyway schema migration, database health, OpenAPI metadata, and request correlation. The development container has access to the Docker daemon for Testcontainers. Use `bash ./mvnw --batch-mode verify` in the Dev Container/Codespace terminal.

## Configuration profiles

- `local`: enabled by Compose; exposes PostgreSQL health details for local diagnosis.
- `test`: used by integration tests; Testcontainers supplies a disposable PostgreSQL database.
- `prod`: hides health details and disables Swagger/OpenAPI. Supply database and application credentials using environment variables or your deployment secret manager.

Key variables:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL; Compose sets it to `jdbc:postgresql://db:5432/<DB_NAME>` |
| `DB_NAME` | PostgreSQL database name |
| `DB_USERNAME` / `DB_PASSWORD` | PostgreSQL credentials |
| `APP_USER` / `APP_PASSWORD` | HTTP Basic credentials for protected application routes |
| `DB_PORT` / `APP_PORT` | Optional host ports, defaulting to `5432` and `8080` |

Never put production credentials in `.env.example`, source control, or logs. For production, inject secrets using the deployment platform and activate `SPRING_PROFILES_ACTIVE=prod`.

## API conventions and errors

- Version API routes under `/api/v1`.
- Use JSON request and response bodies; validate inputs at the API boundary.
- Errors use `application/problem+json` (RFC 9457). Validation failures include an `errors` array with field names and messages; unexpected failures return a generic detail and request ID.
- Send `X-Request-Id` to correlate a request with its structured application log entry. Invalid or oversized IDs are replaced.
- Swagger UI and OpenAPI JSON are enabled outside the production profile for the separate frontend team.
- Missing static resources, including `/favicon.ico`, return 404 Problem Details.

## Docker image

Compose runs the development target with source mounted for rapid iteration. Build the production runtime image separately:

```shell
docker build --target runtime -t ai-articulation-coach-backend:local .
```

The runtime image contains a Java 25 JRE and the packaged application; it runs as a non-root user.

## CI

GitHub Actions uses Temurin Java 25, runs `bash ./mvnw verify` (including Testcontainers integration tests), and verifies the packaged application through Maven's lifecycle. The workflow requires no repository secrets.

## Project management

Backend and frontend work use shared POC task identifiers. Cross-repository blockers should link to the corresponding issue in the other repository. Shared work should have one primary implementation issue and links to participating issues. Use the `frontend`, `backend`, `shared`, `P0`, `P1`, and `testing` labels consistently. Mobile work is feasibility-only and must not delay web delivery; transcript-based assessment must function independently of audio feasibility.

## Troubleshooting

- **Cannot connect to Docker:** Start Docker Desktop/Docker Engine and verify `docker info` succeeds, then retry `docker compose up --build`.
- **Compose reports missing variables:** Copy `.env.example` to `.env` and set all placeholder values.
- **Port already in use:** Change `APP_PORT` or `DB_PORT` in `.env`.
- **Database is still starting:** Check `docker compose ps` and `docker compose logs db`; the app starts only after `pg_isready` succeeds.
- **Application startup failure:** Inspect `docker compose logs app`; check the database URL, credentials, and migration output.
- **Testcontainers cannot reach Docker:** Run tests inside the Dev Container/Codespace or another Docker-enabled environment.

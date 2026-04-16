# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Smart Virtual Queue and Appointment System — a Spring Boot 3.4.3 REST API for managing clinic appointment queues with JWT authentication, backed by PostgreSQL.

## Build & Run Commands

```bash
# Build (skip tests — no tests exist yet)
./mvnw package -DskipTests

# Run locally (requires PostgreSQL and .env file — see .env.example)
./mvnw spring-boot:run

# Docker build & run
docker build -t queue .
docker run -p 8080:8080 --env-file .env queue

# Run tests
./mvnw test
```

Note: System has JDK 21 installed; project targets Java 17. Maven wrapper is not present — use system `mvn` command instead of `./mvnw`.

## Architecture

Standard Spring MVC layered architecture under `com.clinic.queue`:

- **controller/** → REST endpoints (`/api/auth/*`, `/api/appointments`, `/api/health`)
- **service/** → Business logic (AuthService, JwtService)
- **repository/** → Spring Data JPA interfaces with custom `@Query` methods
- **entity/** → JPA entities (User, Appointment) — both use soft deletes via `archivedAt` timestamp
- **dto/** → Request/response objects with Jakarta validation annotations
- **filter/** → `JwtAuthenticationFilter` — extracts Bearer token, sets SecurityContext
- **config/** → `SecurityConfig` (stateless JWT filter chain, CORS), `GlobalExceptionHandler`

## Key Design Decisions

- **Stateless JWT auth**: No sessions. Logout uses in-memory token blacklist (`ConcurrentHashMap` in JwtService). HMAC-SHA256 signing, 24h expiration.
- **Soft deletes**: Entities have `archivedAt` field. Repository queries filter `WHERE archived_at IS NULL`.
- **Database migrations**: Flyway SQL files in `src/main/resources/db/migration/`. Hibernate ddl-auto is `validate` only — all schema changes must go through Flyway.
- **Auto-incrementing token numbers**: Appointments get a daily token number (max+1 per day) assigned in `AppointmentController`.
- **Environment config**: Uses `spring-dotenv` to load `.env` file. Required vars: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
- **CORS**: Hardcoded for `localhost:3000` and `127.0.0.1:5500`.
- **Default seed user**: `admin@clinic.com` / `password123` (created in V1 migration).

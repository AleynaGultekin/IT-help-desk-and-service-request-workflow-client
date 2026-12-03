# IT Help Desk – Group 9

University IT help desk and service request workflow (Kanban, SWE semester project).

## Team
Aleyna Gültekin · Esra Sepik · Sinem Tanrıver

## Tech stack
Java 21, Spring Boot, Maven, PostgreSQL, Docker Compose, GitHub Actions, Jira

## Getting started

### Prerequisites
- Java 21 (e.g. Temurin) — check with `java -version`
- Docker Desktop (running)
- Git
- Maven is **not** required: use the included wrapper `./mvnw`

### 1. Configure environment
```bash
cp .env.example .env
```
`.env` is
git-ignored; never commit it. The defaults work for local development.

> **Port 5432 already in use?** If you have a local PostgreSQL installed, set `DB_PORT=5433` and change the port in `DB_URL` to `5433` in your `.env`.

### 2. Start the database
```bash
docker compose up -d
docker compose ps   # STATUS should be "Up (healthy)"
```

### 3. Run the application
Spring Boot does not read `.env` by itself, so load it into the shell first:
```bash
set -a; source .env; set +a
./mvnw spring-boot:run
```
The log should end with `Started HelpdeskApplication`. Stop it with `Ctrl+C`.

### 4. Stop the database
```bash
docker compose down        # keeps the data
docker compose down -v     # also deletes the data volume
```

## Running tests
```bash
./mvnw -B verify
```
Docker must be running: integration tests start their own PostgreSQL container with Testcontainers (they do not use the compose database). CI runs the same command on every push and pull request.

## Project documents
See `docs/`.

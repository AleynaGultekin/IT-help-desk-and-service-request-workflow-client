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
- Maven is **not** required: use the included wrapper `./mvnw` (`mvnw.cmd` on Windows)

### 1. Configure environment
```bash
cp .env.example .env
```
`.env` is git-ignored; never commit it. Open it and set your own values:

| Variable | Used for |
|---|---|
| `DB_PASSWORD` | PostgreSQL password |
| `DEMO_REQUESTER_PASSWORD` | password of the demo user `requester` |
| `DEMO_TECHNICIAN_PASSWORD` | password of the demo user `technician` |
| `DEMO_MANAGER_PASSWORD` | password of the demo user `manager` |

The application does **not** start without the three `DEMO_*` passwords (they have no defaults). The `change-me` values from `.env.example` are fine for a first try.

> **Login fails with the password from `.env`, or a port setting is ignored?** For Docker Compose, variables already exported in your shell take priority over `.env` (e.g. after `set -a; source .env` for path 2b and a later change of `.env`). Open a new terminal (or `unset` the variables) and run `docker compose up -d --force-recreate`.

> **Port 5432 already in use?** If you have a local PostgreSQL installed, set `DB_PORT=5433` in your `.env`. With path 2a the app talks to the database inside Docker (`db:5432`), so `DB_PORT` only changes the port on your machine. With path 2b the app runs on your machine and uses `DB_URL`, which takes the new port from `.env` (after `set -a; source .env`; on Windows set `DB_URL` as shown in 2b).
>
> **Port 8080 already in use?** Set `APP_PORT=8081` in your `.env` and use that port in the commands below.

### 2a. Run everything with Docker (quickest)
```bash
docker compose up -d --build
docker compose ps                          # db: "Up (healthy)", app: "Up"
curl -s localhost:8080/actuator/health     # {"status":"UP"} within about 60 s
```
The first build downloads all Maven dependencies inside the container and can take a few minutes; later builds are fast.

### 2b. Or: database in Docker, application from Maven (for development)
Start **only** the database, so that the app container does not take port 8080:
```bash
docker compose up -d db
```
Spring Boot does not read `.env` by itself. On macOS/Linux, load it into the shell first:
```bash
set -a; source .env; set +a
./mvnw spring-boot:run
```
The log should end with `Started HelpdeskApplication`. Stop it with `Ctrl+C`.

> **Windows (PowerShell):** set at least the three demo passwords first, then start the app:
> `$env:DEMO_REQUESTER_PASSWORD="change-me"; $env:DEMO_TECHNICIAN_PASSWORD="change-me"; $env:DEMO_MANAGER_PASSWORD="change-me"; .\mvnw.cmd spring-boot:run`
>
> The database settings in `application.properties` default to the values in `.env.example`. If you changed them (e.g. port 5433), set them too, e.g. `$env:DB_URL="jdbc:postgresql://localhost:5433/helpdesk"`.

### 3. Try the API with the demo users
The API uses HTTP Basic. The passwords are the ones in your `.env`.

| User | Id | Role | `POST /api/tickets` |
|---|---|---|---|
| `requester` | 1 | REQUESTER | 201 Created |
| `technician` | 2 | TECHNICIAN | 403 Forbidden |
| `manager` | 3 | MANAGER | 403 Forbidden |

```bash
set -a; source .env; set +a
curl -i -u requester:"$DEMO_REQUESTER_PASSWORD" -X POST localhost:8080/api/tickets \
  -H 'Content-Type: application/json' \
  -d '{"title":"Projector broken","description":"Projector in B-204 does not turn on","category":"Hardware","contactInfo":"ayse@example.com"}'
```
Expected: `HTTP/1.1 201`. A wrong password gives `401`. `/actuator/health` needs no login.

The ids are used in the API: the manager assigns a ticket with `"technicianId": 2`, and tickets created by `requester` have `"requesterId": 1`. The running app has only these three users; `technician2` (id 4) and `requester2` (id 5) are created only when their password property is set, which only the tests do.

### 4. Stop
```bash
docker compose down        # keeps the data
docker compose down -v     # also deletes the data volume
```

> **After pulling HD-120 (Flyway V4, `requester_id NOT NULL`):** if the application does not start because V4 fails, your local volume still has tickets from before HD-101 without a requester. Run `docker compose down -v` once (this deletes only local test data).

## Running tests
```bash
./mvnw -B verify
```
Docker must be running: integration tests start their own PostgreSQL container with Testcontainers (they do not use the compose database). CI runs the same command on every push and pull request.

The tests need **no** `DEMO_*` variables: they read test passwords from `src/test/resources/demo-users-test.properties`, and the scheduled jobs (auto-close, escalation) are switched off in `src/test/resources/config/application.properties`. If you exported the `DEMO_*` variables in your shell (e.g. for path 2b), check once without them before opening a pull request, so a test does not pass only on your machine (DEF-6):

```bash
env -u DEMO_REQUESTER_PASSWORD -u DEMO_TECHNICIAN_PASSWORD -u DEMO_MANAGER_PASSWORD ./mvnw -B clean verify
```

`verify` also runs the JaCoCo coverage check: line coverage of `ticket.domain` and `ticket.service` must be at least 80 %, otherwise the build fails even when all tests pass. Report: `target/site/jacoco/index.html`, details in `docs/coverage.md`.

## Contributing

The full rules are in [`docs/working-agreement.md`](docs/working-agreement.md) and [`docs/kanban-policies.md`](docs/kanban-policies.md). In short:

- **Work item first:** every change has a Jira card (`HD-<n>`). Move it on the board as you work; check the WIP limits before you pull a card or move it to Review.
- **Branch:** `HD-<n>-short-name`, e.g. `HD-91-medium-low-deadlines`.
- **Commits:** `HD-<n>: <what changed>`. TDD cycles use separate commits: `HD-<n>: RED – …`, `HD-<n>: GREEN – …`, `HD-<n>: REFACTOR – …`. A Red must fail on an assertion, not on a compile error. Record each cycle in `docs/tdd/HD-<n>.md`.
- **Pull request:** fill in the template (`.github/pull_request_template.md`): Jira key, TDD box, test notes. Log any AI use in `docs/ai-usage.md`.
- **Merge:** `main` is protected – 1 approval, green CI, branch up to date, all conversations resolved. Use a merge commit whose title starts with the card key and contains the PR number (D4):
  ```bash
  gh pr merge <PR> --merge --delete-branch --subject "HD-<n>: Merge pull request #<PR> – <title>"
  ```
  Type the PR number yourself – do not leave a placeholder.

## Project documents

| Area | Files |
|---|---|
| Requirements | [`proposal.md`](docs/proposal.md), [`SRS.md`](docs/SRS.md) (user and system requirements, NFRs, glossary), [`specifications.md`](docs/specifications.md) (scenarios), [`transition-permissions-draft.md`](docs/transition-permissions-draft.md), [`elicitation/`](docs/elicitation/) (interview, document analysis, requirements reviews, CR-1 answers) |
| Traceability | [`traceability.md`](docs/traceability.md) – requirement → card → test → commit → PR |
| Changes | [`change-log.md`](docs/change-log.md), [`change-requests/`](docs/change-requests/) (impact analysis, e.g. CR-1 escalation) |
| Design | [`uml/`](docs/uml/) – use cases, domain classes, ticket states, sequence diagrams (PlantUML) |
| Testing and quality | [`tdd/`](docs/tdd/) (one record per TDD card), [`coverage.md`](docs/coverage.md) (JaCoCo rule), [`defect-log.md`](docs/defect-log.md) |
| Process | [`working-agreement.md`](docs/working-agreement.md), [`kanban-policies.md`](docs/kanban-policies.md), [`flow-metrics.md`](docs/flow-metrics.md), [`evidence/`](docs/evidence/) (board and chart screenshots), [`meetings/`](docs/meetings/), [`pairing-log.md`](docs/pairing-log.md), [`risks.md`](docs/risks.md), [`ai-usage.md`](docs/ai-usage.md) |
| Releases | [`releases/`](docs/releases/) – release notes and verification (v0.1), [`deploy.md`](docs/deploy.md) – run a released image from GHCR, rollback |

## License

No license chosen – course project (Group 9, agreed on 27 Dec 2026). The repository is public so that the instructor can read it; no right to reuse the code is granted. The third-party dependencies and their licenses (Apache-2.0, MIT, BSD, EPL-2.0 / LGPL-2.1, EDL and others) are listed in `docs/third-party-licenses.txt`.

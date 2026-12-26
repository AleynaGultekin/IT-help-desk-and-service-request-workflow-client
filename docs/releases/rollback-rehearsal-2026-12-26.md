# Rollback rehearsal – 26 Dec 2026 (HD-168)

**Owner:** Esra Sepik · **Procedure:** `docs/deploy.md` (HD-143) · **Machine:** Esra's Mac (Apple M2, images `linux/amd64` with emulation, L7), compose with `docker-compose.deploy.yml`, `DB_PORT=5433` (a local PostgreSQL uses 5432)

**Path:** v0.2 → `main` at `3e36bec` (CI image after a green build) → v0.2. No extra v0.3 tag: the candidate is the image CI pushes for every green `main` commit.

**Why the rollback is safe:** no Flyway migration was added after v0.2 (`git diff v0.2 main -- src/main/resources/db` is empty), so v0.2 runs on the same schema.

**Setup:** the database volume with the NFR-1 seed (5,000 tickets) and ticket 5001 from the v0.2 release check was kept. Compose was started without the `DEMO_*` shell variables, so the app and curl use the same passwords from `.env` (README note, HD-156).

## Results

| Time | Step | Health UP after | Image | Checks |
|---|---|---|---|---|
| 10:24:01 | start v0.2 | 19 s | `…/helpdesk:v0.2` | 5,001 tickets; `GET /api/tickets/1` → 200 without `version` |
| 10:25:33 | upgrade to `main` | 22 s | `…/helpdesk:3e36bec` | `GET /api/tickets/1` → 200 **with** `version` (HD-139); dashboard has `escalationReason` (HD-152); requester creates ticket 5002 → 5,002 tickets |
| 10:26:17 | roll back to v0.2 | 14 s | `…/helpdesk:v0.2` | `GET /api/tickets/5002` → 200 (created on the new version, readable on the old one); no `version`, no `escalationReason`; 5,002 tickets; Flyway versions 1,2,3,4 unchanged |

All three starts are well within NFR-4's 60 s. Upgrade and rollback each took one `docker compose up -d` with a different `APP_VERSION`; no data was lost and no manual database step was needed.

## Observations

- The answer of the create request shows `createdAt` with nanoseconds (`…35.410051045Z`), the same ticket read later shows microseconds (`…35.410051Z`): PostgreSQL stores microseconds, the create answer shows the value before it was stored. Not a rollback problem; noted for clients that compare timestamps.
- Health was checked by polling `/actuator/health` every 2 s; the times include container start and Spring Boot start-up under emulation.
- **Warm starts:** both images were already pulled before the rehearsal, so the times do not include a download (a cold start is measured in the install test, NFR-4).
- **Not rehearsed – rollback across a migration:** there is no migration after v0.2. If v1.0 added one, Flyway in v0.2 would not stop on it by default (`ignoreMigrationPatterns` defaults to `*:future`, so an applied migration newer than the code is ignored), but the schema change itself could break v0.2 – this is why `docs/deploy.md` asks for expand / contract. Under the scope freeze (D25) no migration is expected before v1.0.

## Raw log

~~~
10:24:01 v0.2: health "status":"UP" after 19 s, image ghcr.io/aleynagultekin/helpdesk:v0.2
v0.2 tickets: 5001
v0.2 GET /api/tickets/1: 200, version field: 0
10:25:33 3e36bec: health "status":"UP" after 22 s, image ghcr.io/aleynagultekin/helpdesk:3e36bec
main GET /api/tickets/1: 200, version field: 1
main dashboard has escalationReason: 1
main created: {"id":5002,"title":"Rollback rehearsal ticket","status":"NEW","createdAt":"2026-12-26T07:25:35.410051045Z","requesterId"
main tickets: 5002
10:26:17 v0.2: health "status":"UP" after 14 s, image ghcr.io/aleynagultekin/helpdesk:v0.2
rollback GET /api/tickets/5002: 200, body: {"id":5002,"title":"Rollback rehearsal ticket","status":"NEW","createdAt":"2026-12-26T07:25:35.410051Z","reque
rollback GET /api/tickets/1 version field: 0
rollback dashboard has escalationReason: 0
rollback tickets: 5002
flyway versions: 
flyway versions: 1,2,3,4

~~~

Notes on the raw log: "version field: N" is the **number of times** the field `version` appears in the answer (0 = absent, 1 = present), not its value. A first Flyway query had a quoting error in my command (`\",\"` inside single quotes), so it printed nothing; the second line shows the result (1,2,3,4).

# Deploy and rollback (test environment)

**Card:** HD-143. Runs the image that CI pushes to GHCR (HD-117) instead of building the app locally – the "docker compose pull && up" step of the project plan, used for the v0.2 test deploy (23 Dec) and the rollback rehearsal (26 Dec).

## What gets deployed

CI builds one image per push to `main` and per release tag (`.github/workflows/ci.yml`, job `image`, only after a green `build`):

- `ghcr.io/aleynagultekin/helpdesk:<short sha>` – every `main` commit (7 characters, e.g. `4ed9d78`)
- `ghcr.io/aleynagultekin/helpdesk:v0.2` – a release tag `v*`

`docker-compose.deploy.yml` replaces the local build of the `app` service with this image; the `db` service, the environment and the volume come from `docker-compose.yml`, so both files always use the same settings.

## Before the first deploy

1. Docker running, `.env` created from `.env.example` (see README).
2. **Access to GHCR:** if the package is private, log in once with a GitHub token that has `read:packages`:
   `echo <token> | docker login ghcr.io -u <github user> --password-stdin`
3. **Apple Silicon:** CI builds `linux/amd64` only. `docker-compose.deploy.yml` sets `platform: linux/amd64`, and Docker Desktop runs it with emulation (startup ≈ 11 s on an M2, see below).

## Deploy a version

The commands use explicit `-f` flags so they work in any shell. `APP_VERSION` is required – a tag (`v0.2`) or a short `main` commit SHA.

```bash
APP_VERSION=v0.2 docker compose -f docker-compose.yml -f docker-compose.deploy.yml pull app
APP_VERSION=v0.2 docker compose -f docker-compose.yml -f docker-compose.deploy.yml up -d
curl -s localhost:8080/actuator/health          # {"status":"UP"} within 60 s (NFR-4)
APP_VERSION=v0.2 docker compose -f docker-compose.yml -f docker-compose.deploy.yml ps
```

## Roll back

Rolling back is deploying the older version again – same commands with the older `APP_VERSION`. Before an upgrade, keep a database backup:

```bash
docker compose exec -T db pg_dump -U helpdesk helpdesk > backup-before-<version>.sql
```

**The database is not rolled back with the image.** Flyway migrations of the new version stay in the database when the old image starts again. Therefore:

- A migration must be **backwards compatible** with the previous release (expand/contract: add columns or tables first, remove old ones only in a later release). Then the old image still runs on the newer schema.
- Flyway in the old image will see a migration it does not know. If it refuses to start, restore the backup (`psql ... < backup-before-<version>.sql`) – this loses data written after the upgrade.
- v0.3 will contain the CR-2 migration (V5). It must only add columns, so that the rollback to v0.2 in the rehearsal works without a restore.

## Dry run (22 Dec 2026, Esra's Mac)

Two consecutive `main` images, same database (5,000 seeded tickets, migrations V1–V4 in both):

| Step | Image | Health UP after | Tickets | `GET /api/dashboard` |
|---|---|---|---|---|
| A – deploy | `cf03edb` (HD-135) | 11 s | 5,000 | 200 |
| B – upgrade | `4ed9d78` (HD-138) | 11 s | 5,000 | 200 |
| C – rollback | `cf03edb` | 12 s | 5,000 | 200 |

Both switches stay far below the 60 s of NFR-4 and keep the data. The rehearsal on 26 Dec used the CI image of `main` (`3e36bec`) instead of a v0.3 tag, and no migration was added after v0.2, so a rollback across a migration was not rehearsed (see the section at the end of this file).

## Rollback rehearsal (26 Dec 2026)

v0.2 → `main` (`3e36bec`) → v0.2 with this procedure: health UP after 19 s / 22 s / 14 s, data kept, schema unchanged (no new migration since v0.2). Record: `docs/releases/rollback-rehearsal-2026-12-26.md` (HD-168).

Not rehearsed: a rollback across a migration (none since v0.2). Flyway ignores applied migrations that are newer than the code by default (`ignoreMigrationPatterns = *:future`), so an older version would start, but it could still break on the changed schema – keep schema changes expand / contract.

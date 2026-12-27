# Final report – CI, releases, NFRs, defects and the deadline / escalation / dashboard design

**Author:** Esra Sepik (CI and infrastructure owner; domain: deadlines, overdue, escalation, dashboard) · **Card:** HD-169 · **Decision:** D36 (24 Dec 2026)

Every statement links to its evidence in the repository. The evidence index for the whole project is `docs/EVIDENCE.md`.

## 1. Continuous integration and quality gates

**Pipeline** – `.github/workflows/ci.yml`, GitHub Actions, two jobs:

| Job | When | What |
|---|---|---|
| `build` | every push and pull request | Java 21 (`setup-java`, Maven cache), extra cache for `~/.m2/wrapper`, `./mvnw -B verify` (unit, integration with Testcontainers PostgreSQL, acceptance tests over real HTTP, JaCoCo check), test and coverage reports uploaded as the artifact `test-reports` |
| `image` | only after a green `build`, only for `main` and tags `v*` | builds the Docker image and pushes it to GHCR (`ghcr.io/aleynagultekin/helpdesk`), tagged with the version and the 7-character commit SHA (HD-117) |

**Quality gates**
- **Branch protection on `main`:** changes only through a pull request with one approval, the `build` check green, branch up to date, conversations resolved, no bypass; merge commits only (working agreement; D22 since 24 Dec: the merge message is the PR title).
- **Coverage:** JaCoCo fails the build below 80 % line coverage in `ticket.domain` and `ticket.service` (HD-96, `docs/coverage.md`); measured on 26 Dec at `c1771bc`: domain 99.6 % (247/248 lines), service 100 % (90/90) – NFR-10 met (HD-176). No code changed between `c1771bc` and the v1.0 tag `66597a9` (`git diff c1771bc v1.0 -- src pom.xml` is empty), so the measurement holds for v1.0.
- **Definition of Done (D34, 24 Dec):** run `./mvnw verify` without the local `DEMO_*` variables before opening a PR – a lesson from DEF-6, where a test passed only on a machine that had them set.

**What the pipeline caught or prevented**
- DEF-1: a transient download failure of the Maven distribution blocked the v0.1 PR; caching `~/.m2/wrapper` (HD-90) prevents it.
- DEF-6: a context test that passed locally failed in CI because it did not load the test passwords – found by CI before the merge.
- GitHub Actions were moved to their Node 24 versions, so the runs show no Node 20 deprecation warning (HD-98).

## 2. Releases and rollback

| Release | Date | Tag → commit | Image | Verification |
|---|---|---|---|---|
| v0.1 | 11 Dec 2026 | `v0.1` → `af63b82` | local build (`helpdesk:0.1`) | health UP, repeated independently by Sinem (`docs/releases/v0.1.md`) |
| v0.2 | 22 Dec 2026 | `v0.2` → `7b74751` | `ghcr.io/…/helpdesk:v0.2` from CI run 51000113976 | deployed by version (`APP_VERSION=v0.2`, `docker-compose.deploy.yml`), health UP after 12 s, acceptance scenario 1 with curl (`docs/releases/v0.2.md`) |
| v1.0 | 27 Dec 2026 | `v1.0` → `66597a9` | `ghcr.io/…/helpdesk:v1.0` from CI run 52086729733 | upgraded from v0.2 on the same database (`APP_VERSION=v1.0`), health UP after 13 s, Flyway 1 – 4 unchanged, acceptance scenario 1 with curl using the returned versions (`docs/releases/v1.0.md`) |

**Release notes** list what is new by capability (C1 – C6) with the PRs, the known limitations and the release checks. v0.2's limitations L1 – L9 were updated after the release when cards resolved them (HD-153), but a defect found after the tag was not added to the old notes – it goes into the defect log and the next notes (DEF-8, SR-19).

**Deploy and rollback** – `docs/deploy.md` (HD-143): deploy a version with `APP_VERSION=<tag or SHA>` and `docker-compose.deploy.yml`; roll back by starting the previous version on the same database; back up with `pg_dump`; schema changes must be expand / contract so that the previous version still runs. Deployment is manual with `docs/deploy.md`: CI builds and publishes the image, but no pipeline step deploys it – a stated limitation.

| Rehearsal | Path | Health UP | Result |
|---|---|---|---|
| Dry run, 22 Dec | v0.2 ↔ main | 11 s / 12 s | data kept |
| Rollback rehearsal, 26 Dec (HD-168) | v0.2 → `main` (`3e36bec`) → v0.2 | 19 s / 22 s / 14 s | a ticket created on the new version is readable after the rollback; the new fields (`version`, `escalationReason`) disappear, which proves v0.2 really runs; Flyway 1 – 4 unchanged |

Record: `docs/releases/rollback-rehearsal-2026-12-26.md`. **Not rehearsed:** a rollback across a migration – none was added after v0.2. Flyway ignores applied migrations newer than the code by default (`ignoreMigrationPatterns = *:future`), so an older version would start but could break on a changed schema; hence the expand / contract rule.

## 3. Non-functional requirements (my part)

### NFR-1 – dashboard p95 < 500 ms (5,000 tickets, 20 concurrent requests)

| Measurement | Manager p95 | Technician p95 | SQL statements per request |
|---|---|---|---|
| 1 – baseline (HD-135) | 1,108 ms | 839 ms | 5,001 |
| 3 – after HD-138, median of 3 runs (483 / 535 / 564 ms) | **535 ms** | **479 ms** | 36 |

- **Causes measured:** an N+1 query (every ticket's history loaded separately), bcrypt on every HTTP Basic request (`/actuator/info` p95 337 ms vs `/actuator/health` 18 ms) and about 759 KB of JSON per answer.
- **Fix:** batch loading of the history and reading only open tickets (HD-138); `DashboardServiceQueryCountTest` fails if the N+1 comes back.
- **Result:** met for the technician, **not met for the manager**. The team rejected limiting the lists (CR-5, D28): it would change SR-12 and need the client, and about 300 ms is the login. NFR-1 is a recorded **deviation** of v1.0; DEF-2 stays partly resolved. It is also recorded on the requirements side: SRS 1.1.9 (NFR-1 row) and the change log (CR-5 rejected, D28).
- **Measurement caveat:** ApacheBench ran on the same Mac as the app and the database, so they shared the CPU (`docs/nfr/NFR-1.md`, raw outputs in `docs/nfr/raw/`).

### NFR-4 – health UP within 60 s on a clean machine with only the README

- Own runs: 12 s (v0.2 release check), 11 / 12 s (dry run), 19 / 22 / 14 s (rollback rehearsal) – all warm starts with images already pulled.
- **Fresh-clone rehearsal of the README (HD-156):** health UP after 11 s, and two traps found and documented: shell variables override `.env` for Docker Compose, and a local PostgreSQL can block port 5432.
- **Independent check (HD-174, #143):** the install test with an outside tester (T1, not in Group 9, had never seen the repository; observer Sinem; protocol `docs/install-test/install-test-protocol.md`) judges NFR-4 on the warm start after `docker compose down` (M1b); the cold start with the image build (M1a) is information only (Aleyna's review of #130). Result on 26 Dec: **M1b 8 s – met**; M1a ≤ 173 s (upper bound, image build 139.3 s); README only, 0 hints; findings F1 (timing commands from the observer), F2 (the first start builds the image), F3 (Docker Desktop not started yet, about 40 s). Limitation: one tester, on team member Aleyna's laptop (fresh clone, new image and database volume). Judging NFR-4 on the warm start was a team decision (Aleyna's review of #130, protocol HD-164); the cold start with the first image build (≤ 173 s) would not meet the 60 s limit.

## 4. Defect log and what we learned

`docs/defect-log.md` – 9 defects:

| | High | Medium | Low |
|---|---|---|---|
| Count | 6 (DEF-2, 3, 4, 5, 8, 9) | 2 (DEF-1, 6) | 1 (DEF-7) |

| Found by | Defects |
|---|---|
| Code review | DEF-3 (#60, CSRF), DEF-4 (#99, escalation regression), DEF-5 (#98, missing `version`), DEF-7 (#116, assignee role), DEF-9 (#124, reassignment while On Hold) |
| CI | DEF-1 (Maven download), DEF-6 (missing test configuration) |
| Measurement | DEF-2 (NFR-1) |
| A guard test that turned red | DEF-8 (#122, `start` without assignee check) |

Four defects were fixed before their PR was merged (DEF-3, 4, 6, 9). At the time of writing all are closed except DEF-2 (partly resolved, D28).

**Lessons**
- **Test like a real client:** all security tests used a CSRF helper, so none saw that a real REST client got 401 (DEF-3). Since then the acceptance tests send real HTTP requests (HD-141).
- **Probe the branch and `main`:** a temporary test, red on the branch and green on `main`, proved a regression in review (DEF-4).
- **Local environment hides missing configuration** (DEF-6) → D34.
- **"Green on the first run" is not guaranteed for a guard test:** a guard written for an existing rule turned red and found DEF-8.
- **Rules derived from the history need every transition to write an entry:** DEF-9 showed that a status change without an entry breaks the CR-2 pause.

## 5. Design: deadlines, overdue, escalation and the dashboard

**Time:** every rule takes the time from an injected `Clock` (NFR-9); tests use `Clock.fixed` and, for the acceptance tests, a movable clock.

**Deadlines** – `DeadlineCalculator` (HD-56, HD-79, HD-91, HD-107): first response / resolution in calendar hours per priority (SR-15: Critical 1 / 8 h, High 4 / 24 h, Medium 8 / 72 h, Low 24 / 120 h); no priority counts as Medium (SR-14). A ticket is overdue only **strictly after** a deadline and never if the obligation was met in time (SR-11, E9, HD-106, HD-126). The resolution deadline starts at the creation or at the latest reopen (SR-25).

**Escalation (CR-1, the change challenge)**
- `EscalationPolicy` decides (HD-112, HD-115): High or Critical, New / Assigned / In Progress, strictly after a missed first-response deadline (not yet assigned) or resolution deadline.
- `Ticket.checkEscalation` records the event in the history (HD-124, D16): the missed deadline type, the priority and the time; at most once per deadline type (A8); the manager can remove the flag (SR-24). After a reopen only the resolution deadline is renewed (HD-131, DEF-4).
- `EscalationJob` runs it every 5 minutes in the application (HD-149): it loads New / Assigned / In Progress tickets, saves only those with a new entry and skips tickets changed meanwhile (optimistic locking). The schedulers are switched off in the test suite, so they cannot change test data (review #117).

**Pause while On Hold (CR-2, pair with Sinem, HD-157)**
- The paused time is **derived from the status history** that `hold` / `resume` already write – no new fields, no migration. Holds before the latest reopen do not count; a reassignment from On Hold ends the pause (DEF-9).
- The resolution deadline, the overdue check, the dashboard and the escalation all use the adjusted deadline. The first-response deadline cannot pause in practice: a ticket can be On Hold only after it was assigned.

**Dashboard** – `DashboardService`, `GET /api/dashboard` (HD-128, HD-132, HD-138, HD-152): open, overdue and escalated tickets; the manager sees all, a technician only their own on the dashboard (SR-12) – reading a single ticket by id is still allowed for any technician (D33). Escalated items show the reason (missed deadline type) and the time of the latest escalation (D30). **Not built:** the reassignment suggestion for a Critical ticket escalated twice – SR-23 stays partial.

**Design choice and its cost:** deriving the escalation flag, the paused time and the latest escalation from the history keeps one source of truth and avoids migrations under time pressure. The cost: every status change must write an entry – DEF-9 showed what happens when one does not, and `start` and ordinary assignment are still not recorded (D32 amended, known limitation).

**TDD evidence:** records for every cycle in `docs/tdd/` – HD-56, HD-79, HD-91, HD-106, HD-107, HD-112, HD-115, HD-124, HD-126, HD-128, HD-132, HD-138, HD-149, HD-152, HD-157 (pair). Each Red failed on an assertion, captured on its RED commit.

## 6. AI use in my part

I used AI (Claude) throughout the project, most of all in the TDD cycles: it planned the steps, wrote the skeletons and the Red test templates with blanks, explained failing tests, suggested alternative solutions and placed the code in the files with perl commands. I chose the test values, mostly wrote the Green code from its hints, ran every command and checked that each Red test failed on its assertion; some tests – the scenario 3 acceptance tests and some guard tests – were written by the AI. Most of my infrastructure and documentation also started as AI drafts: the Dockerfile, the CI and JaCoCo configuration, the NFR-1 seed script, the release notes, the defect log structure and this report. I ran the measurements, the releases and the rollback rehearsal myself and checked every number against the outputs. The AI also made mistakes that I had to catch: a card text assumed the wrong behaviour of the DEMO_* variables (HD-156), the first draft of this report had a typo and a claim I could not verify (HD-169), and the v1.0 notes gave a wrong date (HD-181). Looking back, the AI did a large part of the writing, so my share in TDD lies mainly in the decisions, the test values, the Green code and the checking rather than in the test code itself. Every use is recorded in `docs/ai-usage.md`.

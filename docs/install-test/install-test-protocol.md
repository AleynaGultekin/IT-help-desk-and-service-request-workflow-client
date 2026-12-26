# Independent install test – protocol

- **Card:** HD-164 (Sinem) · **Source:** action items of the 24 Dec meeting (`docs/meetings/2026-12-24-team.md`)
- **Requirement:** NFR-4 – after `docker compose up`, the application reports `/actuator/health` UP within 60 s.
- **Why an outside tester:** every team member already has the project running. A person who has never seen the repository
  shows whether the README alone is enough (Aleyna's suggestion on #123: independent NFR-4 evidence).
- **Date:** 26 Dec 2026, 14:01 – 14:08 · **Observer:** Sinem Tanrıver

## 1. Tester

| Item | Value |
|---|---|
| Tester code (e.g. T1) | T1 |
| Background | not a member of Group 9 – Sinem's friend and the younger sister of team member Aleyna; had never seen the repository or the README |
| Real name in the repo | no – code only |

The tester is not a member of Group 9 and has not seen the repository before.

## 2. Environment (filled in before the start)

| Item | Value |
|---|---|
| Computer, OS and version | Aleyna's older MacBook Air, macOS, user account `aaley` (Aleyna agreed to the screenshots in the repo) |
| Processor (Intel / Apple Silicon / AMD) | not recorded |
| Docker Desktop installed before the test? Version | yes – Docker 29.10.2, Docker Compose v5.8.1 |
| Git installed? Version | yes – git 2.50.1 (Java 21.0.13.1 also installed, not needed by the README path) |
| Other PostgreSQL running on port 5432? | no – the database container bound port 5432 without a conflict |
| Network | not recorded |
| Repository commit used (`git rev-parse --short HEAD` on `main` – v1.0 is tagged only on 28 Dec) | `821ac98` (main, 26 Dec 2026 12:22) |

Docker Desktop and Git may be installed before the test. Their installation time is **not** part of the measurement.

## 3. What the tester gets

1. The repository URL.
2. This sentence, and nothing else: *"Please follow the README to start the application on your computer and create one ticket
   as the requester. Think aloud. I will only watch and take notes."*

## 4. Observer rules

- Do not help, point, or answer questions about the steps. Answer only: *"Please do what the README says."*
- If the tester is stuck for **10 minutes** on one step, give **one** hint, write down the hint and the time, then continue.
  A run with a hint is recorded as "completed with help".
- Do not touch the keyboard.
- Write down every place where the tester hesitates, rereads, or does something the README did not intend.

## 5. Measurements

| # | Measurement | Start | End |
|---|---|---|---|
| M1a | Cold start (information) | Enter on the first `docker compose up` (images are downloaded or built) | first `{"status":"UP"}` from `/actuator/health` |
| M1b | **Warm start (NFR-4)** | Enter on `docker compose up` after `docker compose down` (images already there) | first `{"status":"UP"}` from `/actuator/health` |
| M2 | Total setup time | the tester opens the README | first successful ticket creation (HTTP 201) |
| M3 | Hints needed | – | count |

For M1a and M1b the observer runs a stopwatch, or asks the tester to run the README's health check repeatedly until it answers UP. NFR-4 is judged on M1b, the same way as Esra's NFR-4 measurement (`docs/deploy.md`); M1a is kept as information because the first start includes the image download. If NFR-4 is not met on the first warm run, that first result is recorded as it is and any re-runs are listed separately.

## 6. Known traps to watch (do not mention them beforehand)

| Trap | What the README says (HD-156) | What to record |
|---|---|---|
| T-1 | Exported shell variables (`DEMO_*`, `DB_*`) override the values in `.env` | Did the tester get 401 or a wrong password? Did the README note solve it? |
| T-2 | A local PostgreSQL on port 5432 blocks the database container | Did the start fail with a port error? Did the README's `DB_PORT` note solve it? |

## 7. Results

| Item | Result |
|---|---|
| M1a cold start (information) | ≤ 173 s – upper bound (`docker compose up -d --build` at 14:03:03 → app UP by 14:05:56; image build 139.3 s; the health loop started only after the command returned, when the app was already UP) |
| M1b warm start | 8 s (first run: `docker compose up -d` at 14:07:04 → health UP at 14:07:12; no re-runs) |
| NFR-4 (M1b ≤ 60 s) | **met** |
| M2 total setup time | about 5 min 15 s (terminal opened 14:01:13 → ticket created 14:06:28) |
| M3 hints | 0 – T1 started Docker Desktop herself after the first error (F3) |
| Completed | without help |
| Ticket created (HTTP 201, ticket id) | response body with ticket id 1 (fresh database), `createdAt` 2026-12-26T11:06:28Z; the status line `201` is not in the screenshot |
| Trap T-1 hit? Solved by the README? | no – the login with the `.env` password worked (201) |
| Trap T-2 hit? Solved by the README? | no – no local PostgreSQL on port 5432 |

## 8. Findings

| # | Step in the README | What happened | Severity (blocking / slowed down / cosmetic) | Follow-up (README fix, defect DEF-xx, none) |
|---|---|---|---|---|
| F1 | Start / health check | The README has no command that measures the time; the observer gave the timing commands (`date`, a loop on `/actuator/health`) | – (measurement only) | none |
| F2 | First start | The first `docker compose up` builds the image (139.3 s, mostly downloading dependencies), so the cold start is well above 60 s; NFR-4 is judged on the warm start as planned | information | none |
| F3 | Start | The first `docker compose up -d --build` at 14:02:24 failed ("failed to connect to the docker API") because Docker Desktop was not running; T1 opened Docker Desktop herself and retried at 14:03:03 | slowed down (≈ 40 s) | none – the README already says to start Docker Desktop first; T1 had not done it yet |

Every blocking finding becomes a defect in `docs/defect-log.md` and a README fix card.

## 9. Evidence

Replace `2x` with the real date of the test day.


- Terminal screenshots of the whole run (clone, build, health UP, ticket 201, down / up, final checks): `docs/evidence/2026-12-26-install-test-*.jpg`
- Observer notes (this file, sections 7 and 8)

## 10. Limitations

- One tester only – this shows that the README *can* be followed without help, not how hard it is for most people.
- The tester knows they are observed and may be more careful than usual.
- Docker Desktop and Git were installed before the test, so the time a completely new user needs for them is not included.
- **Timing commands from the observer:** T1 followed the README for clone, `.env`, start, health check and ticket; the observer
  gave the extra commands that print the clock and measure the time to health UP. They do not change the setup steps.
- **Machine and people:** run on 26 Dec at 14:01 – 14:08 on team member Aleyna's older MacBook Air, in her user account `aaley`; present: T1 and Sinem (observer). The repository was cloned fresh, and the build downloaded every image layer and created a new database volume, so nothing from an earlier set-up was reused. The account name is visible in the screenshots; Aleyna agreed. Processor and macOS version were not recorded.

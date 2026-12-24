# Independent install test – protocol

- **Card:** HD-164 (Sinem) · **Source:** action items of the 24 Dec meeting (`docs/meetings/2026-12-24-team.md`)
- **Requirement:** NFR-4 – after `docker compose up`, the application reports `/actuator/health` UP within 60 s.
- **Why an outside tester:** every team member already has the project running. A person who has never seen the repository
  shows whether the README alone is enough (Aleyna's suggestion on #123: independent NFR-4 evidence).
- **Date:** 26 or 27 Dec 2026 · **Observer:** Sinem Tanrıver

## 1. Tester

| Item | Value |
|---|---|
| Tester code (e.g. T1) | |
| Background | (e.g. student of another department, uses a computer daily, no Java project experience) |
| Real name in the repo | only with the tester's explicit agreement – default is the code (working agreement: no real personal data) |

The tester is not a member of Group 9 and has not seen the repository before.

## 2. Environment (filled in before the start)

| Item | Value |
|---|---|
| Computer, OS and version | |
| Processor (Intel / Apple Silicon / AMD) | |
| Docker Desktop installed before the test? Version | |
| Git installed? Version | |
| Other PostgreSQL running on port 5432? | yes / no (checked after the test, not before – it is one of the traps) |
| Network | |
| Repository commit used (`git rev-parse --short HEAD` on `main` – v1.0 is tagged only on 28 Dec) | |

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
| M1a cold start (information) | s |
| M1b warm start | s (first run; re-runs: …) |
| NFR-4 (M1b ≤ 60 s) | met / not met |
| M2 total setup time | min |
| M3 hints | |
| Completed | without help / with help / not completed |
| Ticket created (HTTP 201, ticket id) | |
| Trap T-1 hit? Solved by the README? | |
| Trap T-2 hit? Solved by the README? | |

## 8. Findings

| # | Step in the README | What happened | Severity (blocking / slowed down / cosmetic) | Follow-up (README fix, defect DEF-xx, none) |
|---|---|---|---|---|
| | | | | |

Every blocking finding becomes a defect in `docs/defect-log.md` and a README fix card.

## 9. Evidence

Replace `2x` with the real date of the test day.


- Terminal output of the health check that answered UP (screenshot): `docs/evidence/2026-12-2x-install-test-health.png`
- Terminal output of the ticket creation (screenshot): `docs/evidence/2026-12-2x-install-test-ticket.png`
- Observer notes (this file, sections 7 and 8)

## 10. Limitations

- One tester only – this shows that the README *can* be followed without help, not how hard it is for most people.
- The tester knows they are observed and may be more careful than usual.
- Docker Desktop and Git were installed before the test, so the time a completely new user needs for them is not included.

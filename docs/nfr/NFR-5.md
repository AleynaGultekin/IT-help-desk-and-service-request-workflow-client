# NFR-5 – Create a ticket within 1 s

**Card:** HD-147 · **Requirement (SRS):** "The system shall create a ticket within 1 second for at least 95% of 100 consecutive requests,
measured by an integration test using Testcontainers PostgreSQL with 1,000 existing tickets."
**Result: met** – 100 of 100 requests within 1 s in each of 3 runs; p95 59 ms.

## Method (as written in the SRS)
- Test: `src/test/java/com/group9/helpdesk/acceptance/Nfr5CreatePerformanceTest.java` (acceptance-test base, HD-141).
- The app runs on a random port (`@SpringBootTest(webEnvironment = RANDOM_PORT)`), PostgreSQL in Testcontainers.
- Given: 1,000 tickets stored through the repository. When: the demo requester sends 100 consecutive `POST /api/tickets`
  over real HTTP with HTTP Basic (bcrypt password check on every request); each must answer 201.
- The time of each request is measured on the client (`System.nanoTime()` around the call), so it includes HTTP, Spring Security,
  JSON and the database insert. No warm-up request is left out.
- Measurement test written after the feature, not a TDD cycle; it stays in the suite as a regression guard (about 11 s).

## Results (22 Dec 2026)

| Run | Within 1 s | Min | Median | p95 | Max (= first request) |
|---|---|---|---|---|---|
| 1 | 100 / 100 | 54 ms | 56 ms | 59 ms | 222 ms |
| 2 | 100 / 100 | 54 ms | 56 ms | 59 ms | 212 ms |
| 3 | 100 / 100 | 54 ms | 56 ms | 59 ms | 208 ms |

Raw output: `docs/nfr/raw/2026-12-22-nfr5-runs.txt` (runs separated by `---`; the first run appears twice because the screen output was
appended as well).

## Environment
- Apple M5, 16 GB RAM
- openjdk version "21.0.13.1" 2026-11-17 LTS
- Docker version 29.10.2, build 57d3ebd

## Reading
- The first request takes about 210 ms (JVM warm-up, first connection); all others take 54–59 ms, far below the 1 s limit.
- NFR-1 (Esra, `docs/nfr/NFR-1.md`) measured 20 **concurrent** requests, where the bcrypt check alone had a p95 of about 306 ms because
  the requests compete for the CPU. NFR-5 asks for **consecutive** requests, so the two results come from different loads and are
  not directly comparable.

## How to repeat
`./mvnw test -Dtest=Nfr5CreatePerformanceTest` (Docker needed); the numbers are printed in the line starting with `NFR-5:`.

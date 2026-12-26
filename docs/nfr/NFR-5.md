# NFR-5 – Create a ticket within 1 s

**Card:** HD-147 · **Requirement (SRS):** "The system shall create a ticket within 1 second for at least 95% of 100 consecutive requests,
measured by an integration test using Testcontainers PostgreSQL with 1,000 existing tickets."
**Result: met** – 100 of 100 requests within 1 s in each of 3 runs; p95 58–59 ms.

## Method (as written in the SRS)
- Test: `src/test/java/com/group9/helpdesk/acceptance/Nfr5CreatePerformanceTest.java` (acceptance-test base, HD-141).
- The app runs on a random port (`@SpringBootTest(webEnvironment = RANDOM_PORT)`), PostgreSQL in Testcontainers.
- Given: 1,000 tickets are saved through `TicketRepository.saveAll`, and the test checks `repository.count() == 1,000` before the
  measured requests start.
- When: the demo requester sends 100 consecutive `POST /api/tickets` over real HTTP with HTTP Basic; each must answer 201.
- The time of each request is measured on the client (`System.nanoTime()` around the call), so it includes HTTP, Spring Security
  (password check), JSON and the database insert. No warm-up request is left out.
- p95 is the nearest rank: the 95th of the 100 sorted times.
- Login baseline (context, not part of NFR-5): 100 consecutive `GET /actuator/info` with the same demo user, i.e. only the HTTP Basic check.
- The demo users in the test come from the same `DemoUsersConfig` as in the running app (`PasswordEncoderFactories`, bcrypt with its
  default cost 10); the tests do not lower the cost.
- Measurement test written after the feature, not a TDD cycle; it stays in the suite as a regression guard (about 16 s).

## Results (22 Dec 2026)

| Run | Within 1 s | Min | Median | p95 | Max (= first request) | Login only: median / p95 |
|---|---|---|---|---|---|---|
| 1 | 100 / 100 | 54 ms | 56 ms | 59 ms | 220 ms | 53 / 53 ms |
| 2 | 100 / 100 | 54 ms | 56 ms | 58 ms | 207 ms | 53 / 54 ms |
| 3 | 100 / 100 | 54 ms | 56 ms | 58 ms | 211 ms | 53 / 56 ms |

Raw output: `docs/nfr/raw/2026-12-22-nfr5-runs.txt` (one block per run).

## Environment
- Apple M5, 16 GB RAM
- openjdk version "21.0.13.1" 2026-11-17 LTS
- Docker version 29.10.2, build 57d3ebd

## Reading
- The first request takes about 210 ms (JVM warm-up, first connection); all others take 54–59 ms, far below the 1 s limit.
- Almost all of a create is the login: the HTTP Basic check alone takes about 53 ms per request (bcrypt), the whole create about 56 ms.
- This does not contradict NFR-1 (`docs/nfr/NFR-1.md`, Esra): there, 20 **concurrent** requests compete for the CPU and the same bcrypt
  check reached a p95 of about 306 ms. NFR-5 asks for **consecutive** requests, so each check runs alone. Same encoder, different load.

## How to repeat
`./mvnw test -Dtest=Nfr5CreatePerformanceTest` (Docker needed); the numbers are printed in the lines starting with `NFR-5`.

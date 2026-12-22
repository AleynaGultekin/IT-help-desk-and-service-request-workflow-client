# NFR-1 – Dashboard performance: measurement 1 (baseline)

**Card:** HD-135 · **Requirement:** NFR-1 – `GET /api/dashboard` p95 < 500 ms with 5,000 tickets and 20 concurrent requests, Docker Compose locally.
**Result: not met** – p95 = **1,108 ms** (manager), 839 ms (technician). Causes found and measured below; the fix is a follow-up card with a before/after measurement.

## Environment

- Date: 22 Dec 2026, 09:11–09:13 (Istanbul). Commit `6285911` (main after HD-132).
- Machine: Apple M2 (Mac14,2), 8 cores, 16 GB. Docker 29.6.1 with 8 CPUs and ≈ 7.75 GiB.
- `docker compose up -d --build` (app + PostgreSQL 17), ApacheBench 2.3. Raw outputs: `docs/nfr/raw/2026-12-22-*.txt`.

## Data

`scripts/nfr1-seed.sql` inserts 5,000 synthetic tickets (title prefix `SEED-NFR1`) and 3,500 history rows:
NEW 1,500 · ASSIGNED 1,000 · IN_PROGRESS 500 · ON_HOLD 500 · RESOLVED 1,000 · CLOSED 500. Priorities rotate LOW–CRITICAL, every 5th ticket has none (= Medium, SR-14); assigned tickets go half to technician 2, half to 7; creation times spread over ≈ 10 days, so part of them are overdue. The dashboard answer for the manager is ≈ 759 KB (≈ 3,500 open tickets).

## Results

| Run | Requests | p50 | **p95** | p99 | max | Req/s |
|---|---|---|---|---|---|---|
| Single request, cold | 1 | 895 ms | – | – | – | – |
| Single request, warm (10 in a row) | 10 | ≈ 400 ms | – | – | – | – |
| **Manager**, 20 concurrent | 400 | 721 ms | **1,108 ms** | 1,578 ms | 1,697 ms | 25.3 |
| **Technician 2**, 20 concurrent | 400 | 633 ms | **839 ms** | 920 ms | 987 ms | 30.4 |

No errors and no non-2xx answers. The ab runs started after the 10 warm-up requests; all 400 ab requests are counted, none is excluded. ab reports 112 "failed" requests for the technician, all of type `Length`: the answer size changed during the run because tickets became overdue while the clock moved on – not an error.

## Why it is slow (measured)

| Check (20 concurrent, p95) | Result | Meaning |
|---|---|---|
| `GET /actuator/health` (no login) | 18 ms | the application itself is fast |
| `GET /actuator/info` (HTTP Basic) | 337 ms | the password is checked with **bcrypt on every request** (stateless HTTP Basic) |
| SQL statements for one dashboard request (PostgreSQL `log_statement = 'all'`, switched on for one request only) | **5,001** | **N+1:** one select for all tickets, then one select of `ticket_history` per ticket (5,000) |

The login alone takes about a third of the p95; the 5,000 history selects and the 759 KB JSON make up most of the rest.

## Next steps (follow-up card)

1. **N+1:** load the history in batches (`spring.jpa.properties.hibernate.default_batch_fetch_size`) and read only open tickets from the database (`findByStatusIn`), then measure again with the same seed and commands.
2. **Login cost:** bcrypt per request is the price of stateless HTTP Basic. Options (lower bcrypt cost for the demo users, or a token/session) are a security trade-off for the team to decide; the measurement records both numbers separately.

## How to repeat

```bash
docker compose up -d --build
docker compose exec -T db psql -U helpdesk -d helpdesk < scripts/nfr1-seed.sql
set -a; source .env; set +a
for i in $(seq 1 10); do curl -s -o /dev/null -w "%{time_total}\n" -u manager:"$DEMO_MANAGER_PASSWORD" localhost:8080/api/dashboard; done
ab -n 400 -c 20 -A "manager:$DEMO_MANAGER_PASSWORD" http://localhost:8080/api/dashboard
ab -n 400 -c 20 -A "technician:$DEMO_TECHNICIAN_PASSWORD" http://localhost:8080/api/dashboard
```
Clean up: `DELETE FROM ticket WHERE title LIKE 'SEED-NFR1 %';`

# Test coverage (JaCoCo)

**Card:** HD-96 · **Requirement:** NFR-10 / project plan: ≥ 80 % line coverage in the core domain.

## Rule

`./mvnw -B verify` runs JaCoCo after the tests:

1. `report`: writes `target/site/jacoco/` (HTML, XML, CSV).
2. `check`: **fails the build** if line coverage is below **80 %** in any of these packages:
   - `com.group9.helpdesk.ticket.domain`
   - `com.group9.helpdesk.ticket.service`

The report is written before the check, so it is there also when the check fails. CI uploads it in the `test-reports` artifact (`if: always()`).

## Scope and exclusions

| Package | In the 80 % rule? | Why |
|---|---|---|
| `ticket.domain` | yes | business rules (transitions, reopen, deadlines) |
| `ticket.service` | yes | application logic |
| `ticket.api` | no – measured only | controllers, covered by MockMvc tests; thin layer |
| `config` | no – measured only | Spring configuration (e.g. `Clock` bean) |
| `com.group9.helpdesk` (main class) | no – measured only | `main()` is started by Spring, not by unit tests |

DTOs and entities without logic will also stay outside the rule. If a class is excluded later, it is listed here with the reason.

## Measurements

| Date | Commit | `ticket.domain` | Note |
|---|---|---|---|
| 17 Dec 2026 | `341199d` | 88.2 % (75/85 lines) | first measurement; `ticket.api` 100 %, `config` 100 %, main class 33.3 % |
| 26 Dec 2026 | `c1771bc` | 99.6 % (247/248 lines) | `ticket.service` 100 % (90/90 lines); 245 tests, 0 failures; CI run 51942082707 green ("All coverage checks have been met") – before the v1.0 tag (HD-176) |

## Check that the rule works

On 17 Dec 2026 the minimum was set to 0.95 for one local run (not committed): `BUILD FAILURE – Coverage checks have not been met`. Back at 0.80: `All coverage checks have been met`, `BUILD SUCCESS`.

## How to look at the report

Locally: `./mvnw -B verify`, then `open target/site/jacoco/index.html`.
In CI: the run page → Artifacts → `test-reports` → `site/jacoco/index.html`.

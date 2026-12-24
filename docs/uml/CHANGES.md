# UML changes

> Owner: Sinem Tanrıver. The project plan asks for the old and the new version of every diagram that changes after a change request. The old versions are kept in `docs/uml/v1.0/` (as in the SRS v1.0 baseline, 10 Dec 2026).

## Class diagram – `domain-classes.puml` (v1.0 → v1.1, 17 Dec 2026)

| Element | v1.0 | v1.1 | Why |
|---|---|---|---|
| `Escalation` (new) | – | deadline type, priority, reason, escalatedAt, removedAt, removedBy; `Ticket 1 *-- 0..2 Escalation` | CR-1: escalation is a flag, not a status (E3); at most once per deadline type (A8); manual removal is recorded (SR-24) |
| `DeadlineType` (new enum) | – | FIRST_RESPONSE, RESOLUTION | CR-1: SR-21 (a) and (b), SR-22 |
| `TicketHistory` → `TicketHistoryEntry` | class `TicketHistory` with id, changedAt, fieldName, oldValue, newValue | record `TicketHistoryEntry(changedAt, changedBy, fieldName, oldValue, newValue, reason)` as in the code (HD-102); `changedBy` 0..1 (system entries such as auto-close or escalation have no user) | HD-102 added `reason` (SR-13). The plan's "StatusHistory" = entries with fieldName "status". Reopen (SR-13), escalation (SR-22) and the old resolution deadline (SR-25) are planned as entries too |
| `Ticket.onHoldSince`, `totalOnHold` | – | added, marked as planned | CR-2: deadlines pause while On Hold (F1) |
| `Ticket` operations | none shown | `assign`, `start`, `resolve`, `reopen(userId, role, reason, clock)`, `getHistory()`, `isEscalated()` (planned) | matches the code after HD-76, HD-77, HD-94, HD-102, HD-105 |
| `ReopenPolicy` | `MAX_REOPENS`, `canReopen` | + `REOPEN_WINDOW`, `isWithinReopenWindow` | HD-89 (SR-10) |
| `DeadlineCalculator` | response deadline and overdue | + `resolutionDeadline(priority, start)` | SR-15, SR-25 (start = creation or reopening time) |
| Note on `Ticket` | open questions 8 and 9 | answered: first response = assignment; reopen rules and order; SR-25 | client reviews 1 and 2; HD-105; A7 / A10 confirmed |

## State diagram – `ticket-states.puml` (v1.0 → v1.1, 17 Dec 2026)

| Element | v1.0 | v1.1 | Why |
|---|---|---|---|
| States and transitions | T1 – T16 | unchanged | CR-1 and CR-2 add no state: escalation is a flag (E3), On Hold already exists |
| T12 guard | "requester or manager", `now <= resolvedAt + 7 days` | "owner or manager", `now <= latest resolvedAt + 7 days`, SR-8 added | HD-105 R9 (403); A7 confirmed by the client |
| Note on On Hold (new) | – | CR-2: both deadlines pause while On Hold; CR-1: no escalation while On Hold | CR-2 (F1), CR-1 (E8) |
| Note on Resolved (new) | – | T12 sets a new resolution deadline (SR-25); a new resolution restarts the window | CR-1 (F3), A7 |
| Note on Closed | T13, T14 | + escalation is not drawn because it is not a state | CR-1 (E3) |
| T8 | dashed, open question | unchanged – still open (SRS section 9) | – |

## Review #75 (Aleyna, 17 Dec 2026)

| Element | Change |
|---|---|
| `<<planned>>` | `Escalation`, `DeadlineType`, `isEscalated()`, `resolutionDeadline(...)`, `onHoldSince`, `totalOnHold` are marked as not in the code yet |
| `DeadlineCalculator` | + `isResponseOverdue(priority, createdAt, firstRespondedAt)` from HD-106 (#72) |
| Escalation note | ends at the first resolution after it or at manual removal; a reopen does not bring it back (A9) |
| TicketHistoryEntry note | escalation entry format agreed on #74 (fieldName "escalation", newValue FIRST_RESPONSE / RESOLUTION / REMOVED) |

## Sequence diagram – `seq-reopen-ticket.puml` (design → v1.1, 17 Dec 2026)

| Element | Before (design) | v1.1 | Why |
|---|---|---|---|
| Where the checks are | in `TicketService` before calling `Ticket.reopen` | inside `Ticket.reopen(userId, role, reason, clock)`; the service maps the exceptions to 403 / 409 / 400 | HD-105 put the rules in the domain method (R1 – R6, R9) |
| 403 | "neither the owner nor the manager" | + "a null owner never matches" | R9, Aleyna's note on HD-101 (#70) |
| Window | `resolvedAt` | latest `resolvedAt` | A7, confirmed by the client |
| Success | history entry | history entry (R8) and new resolution deadline (R7, SR-25) marked as planned | not implemented yet |

The old version is in `docs/uml/v1.0/seq-reopen-ticket.puml`.

## Follow-up (19 Dec 2026, HD-113)

| Element | Change | Why |
|---|---|---|
| `DeadlineCalculator.resolutionDeadline` | «planned» removed; parameter named `createdAt` as in the code | implemented in HD-107 (#76); for SR-25 the reopening time is passed as the start |
| TicketHistoryEntry note | reopen entry is implemented | HD-113 (R8) |
| `seq-reopen-ticket.puml` | history entry on success is no longer "planned" | HD-113 (R8) |
| `Ticket.autoCloseIfDue(clock): boolean` | added (T10 in the state diagram was already there) | HD-116 (SR-26) |
| `AutoCloseJob` (new) | nightly job that calls `Ticket.autoCloseIfDue` for Resolved tickets | HD-119 (SR-26) |
| `Ticket.hold(...)`, `Ticket.resume(...)` | added (T5, T6 were already in the state diagram) | HD-123 (SR-19) |
| `seq-reopen-ticket.puml` v1.2 | SecurityConfig role check (403, service not called) and version check (409, SR-20) before the domain; new resolution deadline (R7) no longer "planned"; 403 from SecurityConfig shown as ProblemDetail; note on the check order | HD-121 (#98), HD-127 (SR-25), HD-137 (#105); HD-136 |
| `seq-resolve-ticket.puml` v1.1 | SecurityConfig role check and version check (409, SR-20) added; `resolvedAt` and the ProblemDetail mapping no longer "planned"; 403 from SecurityConfig shown as ProblemDetail | HD-121 (#98), HD-77, HD-137 (#105); HD-136 |
| `Ticket` – CR-2 | `onHoldSince` / `totalOnHold` removed (never built: the time On Hold is derived from the status history); private `timeOnHold(now)` added; `DeadlineCalculator.now()` added; class note and state-diagram On Hold note: only the resolution deadline pauses (F-a) | HD-157 (CR-2); HD-158 |
| `ticket-states.puml` v1.3 | T2 and T11 marked deferred (CR-6), T9 marked cut (D29) | HD-162 (24 Dec meeting) |

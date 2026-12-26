# NFR-3 – Usability test plan and results

- **Requirement (SRS NFR-3):** At least 4 of 5 test users shall complete the "create a ticket" task without help within 2 minutes, measured with students from another group using a written task card.
- **Owner:** Sinem Tanrıver · **Jira:** HD-129 (form), HD-130 (test) · **Planned date:** 25 Dec 2026 · **Run on:** 26 Dec 2026, 11:24 – 11:50 (moved by one day, participants' availability)
- **Product version:** `main` at `3e36bec`, built with `docker compose up -d --build` on 26 Dec 2026

## 1. Pass rule

| Item | Rule |
|---|---|
| Success | The page shows "Ticket #N created. Status: NEW." |
| Time limit | ≤ 120 s. The stopwatch starts when the moderator opens the page (after the participant has read the card and said "Start"), so **the browser login dialog is included** in the time; it stops at the success message |
| Without help | The moderator gives **no** hint about the page. If the participant asks and the moderator must help, the run counts as **failed** (assisted). Repeating the task card text is not help. |
| NFR-3 met | **At least 4 of 5** runs are successful, within 120 s and without help |

## 2. Participants

- 5 students from **another group** (not Group 9), who have not seen our product.
- Recorded only as **P1 – P5** (no names, no student numbers). Each participant agrees verbally before starting; they can stop at any time.
- Background question (one line): "Have you ever reported an IT problem online? (yes / no)"

## 3. Setup (same for every participant)

1. Sinem's Mac, `docker compose up -d --build`, `/actuator/health` → `UP`.
2. Chrome **guest / private window** for each participant, so the previous login is not remembered.
3. **Browser auto-translation off** (the page is in English; on 21 Dec Chrome translated it and named the button differently in two places).
4. Start page: `http://localhost:8080/` typed into the address bar, cursor in the address bar, page not yet opened.
5. Stopwatch (phone). The moderator sits beside the participant and only observes.

## 4. Task card (printed, given to the participant)

> **Task: report an IT problem**
>
> You are a student. The projector in room **B-204** does not turn on.
> Report this problem to the university IT help desk using the web page that is open in the browser.
>
> - Log in with user name **requester** and password **change-me**.
>
> *(Moderator note, not on the card: `change-me` is the demo placeholder from `.env.example`, not a real password.)*
> - Use the category that fits the problem best.
> - Give your e-mail address as contact (you may use **student@example.com**).
>
> You are done when the page tells you that your ticket was created.
>
> The time starts when the page opens and includes the login.
> Please think aloud if you like. Say **"Start"** when you are ready.

## 5. Procedure (per participant, about 5 minutes)

1. Read the consent sentence: "We are testing the web page, not you. You can stop at any time. We only note times and comments, no names."
2. Give the task card. Participant reads it and says "Start" → the moderator presses Enter in the address bar and starts the stopwatch.
3. Stop the stopwatch when the success message appears (or at 120 s, or when the participant gives up).
4. Note errors (e.g. wrong login, empty field warning, wrong category) and any help asked.
5. SUS questionnaire (section 7), then one open question: "What was confusing, if anything?"
6. Delete the participant's ticket is **not** needed; ticket ids are noted in the table.

## 6. Results (26 Dec 2026)

The participants were five students from another project group of the course (section 2). All five sessions were face to face on Sinem's Mac, one participant at a time: task, then the SUS questionnaire and the open question,
then the next participant. The end time is the server's `createdAt` of the ticket (converted from UTC to Turkish time, UTC+3);
the start time was noted by the moderator when the page was opened (see the limitations in section 9).

| Participant | Start (noted) | Ticket created (server) | Time (s) | Success | Help needed | Errors / observations | Ticket # | SUS score |
|---|---|---|---|---|---|---|---|---|
| P1 | 11:24 (no seconds noted) | 11:25:05 | ≤ 65 | yes | no | 0 | #13 | 95.0 |
| P2 | 11:32:24 | 11:33:14 | 50 | yes | no | 0 | #14 | 85.0 |
| P3 | 11:37:00 | 11:38:40 | 100 | yes | no | 0 (no validation message; see section 9) | #15 | 97.5 |
| P4 | 11:44:19 | 11:45:00 | 41 | yes | no | 0 | #16 | 95.0 |
| P5 | 11:46:57 | 11:47:55 | 58 | yes | no | 0 | #17 | 97.5 |

**Summary:** **5 of 5** successful within 120 s without help → NFR-3 **met**. Median time: **58 s** (mean 62.8 s, longest 100 s).
Mean SUS: **94.0** (median 95.0; 68 is the usual average).

Raw SUS answers (1 – 5):

| Item | P1 | P2 | P3 | P4 | P5 |
|---|---|---|---|---|---|
| 1 | 5 | 3 | 5 | 5 | 5 |
| 2 | 1 | 1 | 1 | 1 | 1 |
| 3 | 5 | 5 | 4 | 5 | 4 |
| 4 | 1 | 1 | 1 | 1 | 1 |
| 5 | 5 | 5 | 5 | 5 | 5 |
| 6 | 1 | 1 | 1 | 1 | 1 |
| 7 | 4 | 2 | 5 | 4 | 5 |
| 8 | 1 | 1 | 1 | 1 | 1 |
| 9 | 4 | 4 | 5 | 4 | 5 |
| 10 | 1 | 1 | 1 | 1 | 1 |

Answers to "What was confusing, if anything?":
- P1: nothing was difficult, easy to use.
- P2: the "What happened?" field was a little difficult.
- P3: summarising the problem in a short title was difficult.
- P4: easy to use overall, nothing difficult.
- P5: had difficulty with the "What happened?" field.

### Earlier attempts on the same day (not used)

Before the valid sessions, the same five participants (P1 – P5) took part in two attempts that did not follow the protocol:

| Attempt | Tickets (server time, TR) | What went against the protocol | Outcome |
|---|---|---|---|
| A | #3 – #7, 10:52:34 – 10:54:09 | The five tasks were run one right after another (17 – 33 s between two tickets, login included); no individual start or end times were recorded, and the times noted afterwards did not match the server times | Not used |
| B | #8 – #12, 11:10:21 – 11:12:26 | All five tasks were run back to back and the SUS questionnaire was filled in afterwards for everyone; no individual start times, help or errors were recorded | Not used |

Because of these attempts the participants had already used the form twice before the valid session (learning effect, section 9).

Evidence: `docs/evidence/2026-12-26-nfr3-tickets.txt` (tickets #13 – #17 read from the API, `createdAt` in UTC).

## 7. SUS questionnaire (1 = strongly disagree … 5 = strongly agree)

1. I think that I would like to use this system frequently.
2. I found the system unnecessarily complex.
3. I thought the system was easy to use.
4. I think that I would need the support of a technical person to be able to use this system.
5. I found the various functions in this system were well integrated.
6. I thought there was too much inconsistency in this system.
7. I would imagine that most people would learn to use this system very quickly.
8. I found the system very cumbersome to use.
9. I felt very confident using the system.
10. I needed to learn a lot of things before I could get going with this system.

**Score:** odd items → (answer − 1), even items → (5 − answer); sum × 2.5 = 0 – 100. SUS is extra information; the pass rule is section 1.

## 8. Findings and follow-up (fill in after the test)

| # | Finding | Seen by | Severity | Decision / Jira card |
|---|---|---|---|---|
| F1 | Unclear how much to write in the "What happened?" (description) field | P2, P5 | Low – did not slow them past the limit | Future: a short placeholder or example text; not in v1.0 (scope freeze D25) |
| F2 | Summarising the problem in a short title is not easy | P3 | Low | Future: an example in the title placeholder; not in v1.0 |
| F3 | The page is in English for Turkish-speaking students | (all; seen in earlier comments) | Low | Known limitation (section 9) |

## 9. Known limitations

- The login is the browser's own HTTP Basic dialog (no custom login page); it is part of the measured time.
- 5 participants from one other group is a small, convenience sample; the result shows that the form is usable for the MVP, not a general usability claim.
- The test runs on a local Docker set-up, not on a deployed server.
- **Start times:** noted by the moderator from the phone clock when the page was opened, not with a separate stopwatch; P1's start
  has no seconds (11:24), so 65 s is an upper bound. The durations are therefore approximate; all are clearly below 120 s.
- **P3 end time:** the moderator noted 11:38:02, the server created the ticket at 11:38:40. P3 saw no validation message and
  submitted once, so the difference comes from the moderator's note; the server time is used, which gives the longer duration
  (100 s instead of 62 s).
- The API shows when a ticket was created, not who created it: all tickets use the same `requester` account, so participant
  identity and "no help" rest on the moderator's notes.
- The SUS items were read in English and then in Turkish (informal translation), so that every participant understood them.
- The user interface is in English (F3).
- **Learning effect:** the participants had used the form twice in the earlier attempts A and B (#3 – #12, section 6), so the
  valid session was their third use. The times and SUS scores therefore show the form after short practice, not a true first
  use; section 2 ("have not seen our product") is not fully met. Only #13 – #17 are used.

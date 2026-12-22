# NFR-3 – Usability test plan and results

- **Requirement (SRS NFR-3):** At least 4 of 5 test users shall complete the "create a ticket" task without help within 2 minutes, measured with students from another group using a written task card.
- **Owner:** Sinem Tanrıver · **Jira:** HD-129 (form), HD-130 (test) · **Planned date:** 25 Dec 2026
- **Product version:** branch / commit under test: `________` (fill in on the day: `git rev-parse --short HEAD`)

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

## 6. Results (fill in on 25 Dec)

| Participant | Time (s) | Success | Help needed | Errors / observations | Ticket # | SUS score |
|---|---|---|---|---|---|---|
| P1 | | | | | | |
| P2 | | | | | | |
| P3 | | | | | | |
| P4 | | | | | | |
| P5 | | | | | | |

**Summary:** ___ of 5 successful within 120 s without help → NFR-3 **met / not met**. Median time: ___ s. Mean SUS: ___.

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
| F1 | | | | |

## 9. Known limitations

- The login is the browser's own HTTP Basic dialog (no custom login page); it is part of the measured time.
- 5 participants from one other group is a small, convenience sample; the result shows that the form is usable for the MVP, not a general usability claim.
- The test runs on a local Docker set-up, not on a deployed server.

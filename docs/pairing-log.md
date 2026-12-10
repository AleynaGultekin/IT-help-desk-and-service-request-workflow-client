# Pairing log

> Project plan: at least one pair session per week – participants, Jira card and what we learned.
> Driver = at the keyboard; navigator = reviews, asks, checks the requirement.

| Date | Duration | Driver | Navigator | Card | Mode | What we did | What we learned |
|---|---|---|---|---|---|---|---|
| 10 Dec 2026 | 16:45–17:21 – same room as Esra; Sinem also finished HD-78 until ~17:01 and paired on HD-79 ~17:04–17:12; full-time navigator from ~17:12 | Aleyna | Sinem | HD-75 | in person | TDD #2 (SR-16): two Red/Green steps (19 characters → 400, 20 → Resolved) and a Refactor; commits co-authored | One general `InvalidTicketInputException` for all 400 cases; the navigator caught a wrong expected exception (403 instead of 400) in the first test draft; SR-16's category check is still open (HD-76) |
| 10 Dec 2026 | 17:04–17:12 | Sinem | Esra | HD-79 | in person | TDD: CRITICAL response deadline = 1 hour (SR-15); RED + GREEN | Keep GREEN minimal: only the priority the test needs. The other durations come with their own tests, and the Refactor waits until there are more than two cases. |
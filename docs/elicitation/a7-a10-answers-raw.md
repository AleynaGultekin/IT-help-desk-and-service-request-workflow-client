# A7 and A10 – Client answers (raw)

> Simulated client: Sümeyye Nur Genç as IT Unit Manager. Questions sent by Sinem Tanrıver on 17 Dec 2026; answers received in writing on 17 Dec 2026. The client answered in Turkish; below is the team's English translation, kept as close to her wording as possible.

## Questions (as sent)

1. A ticket can be reopened within 7 days after it was resolved. If a ticket is reopened, resolved again and then the requester wants to reopen it once more, should the 7 days count from the **latest** resolution, or from the first one?
2. After a reopen, the ticket gets a new resolution deadline from the reopening time (as you confirmed for CR-1). If the manager then changes the priority of the reopened ticket, should the resolution deadline be recalculated from the reopening time with the new priority?

## Answers (English translation by the team)

**Sümeyye Nur Genç – my answer as IT Unit Manager:**

1. **The 7-day period should be calculated from the latest resolution date.** When a ticket is reopened and set to RESOLVED again, the 7-day period should reset and start from the new resolution date.
2. **Yes, the resolution deadline should be recalculated.** When the priority changes, the new deadline should be based on the time the ticket was last reopened and on the current priority. The deadline should be calculated from the reopening time, not from the time of the priority change.

You may add both rules to the requirements.

## Result

| # | Assumption | Result |
|---|---|---|
| A7 | The 7-day reopen window counts from the latest resolution | **Confirmed** – a new resolution restarts the window |
| A10 | Priority change after a reopen: resolution deadline from the (latest) reopening time with the new priority | **Confirmed** – not from the time of the priority change |

# Jira export – 27 Dec 2026

`2026-12-27-jira-export.csv`: all cards of the Jira project HD (153 cards, HD-1 – HD-182), exported on 27 Dec 2026 from "Issues" with the JQL `project = HD ORDER BY key ASC`, "CSV (all fields)". It is the backup of the board for the evidence index (risk R13).

- **Snapshot:** taken while HD-182 (this export) was still in progress; every other card is Done.
- **Removed columns:** the six account-ID columns (project lead, assignee, reporter, creator, watchers ×2), because they identify people and add nothing to the evidence; the same account IDs inside the comment cells (each comment starts with "date;account id;text") and the uploader IDs in the attachment columns were replaced with "[account id removed]". The export has no e-mail addresses.
- **Language:** the Jira interface was Turkish, so column and status names are Turkish: Özet = Summary, Konu anahtarı = Issue key, Konu Türü = Issue type (Görev = Task, Hikaye = Story), Durum = Status (Tamam = Done, Devam Ediyor = In Progress), Atanan Kişi = Assignee, Oluşturulan = Created, Çözülme Tarihi = Resolved, Açıklama = Description, Etiketler = Labels.
- **Missing numbers:**
  - HD-23 – HD-44: the backlog CSV was imported twice on 3 Dec; the duplicate set was deleted the same day (WIP violation 20/3 in `docs/flow-metrics.md`).
  - HD-46 – HD-50: created by mistake in week 1 and deleted.
  - HD-140: a duplicate of HD-139, deleted.
  - HD-172: an empty card created by mistake while linking HD-60 on 26 Dec, deleted.
- **Capability cards:** HD-1 – HD-6 (C1 – C6) are umbrella cards; they were closed on 26 – 27 Dec with a comment that lists the delivering cards, SRs, acceptance tests and limitations. HD-60 is a duplicate of HD-96, closed on 26 Dec. None of them is counted in the Week 4 throughput.

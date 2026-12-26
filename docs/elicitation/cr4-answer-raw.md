# CR-4 – Client answer (raw)

| | |
| --- | --- |
| Date | 24 December 2026 |
| Client role | IT Unit Manager of a university IT unit |
| Role-player | Sümeyye Nur Genç |
| Asked by | Sinem Tanrıver, in writing (chat), after the team meeting (D27) |
| Evidence | `docs/evidence/2026-12-24-client-cr4.png` |

## Question (sent in English)

Our MVP has no "list all tickets" screen – requesters open a ticket by its id, and managers / technicians use the dashboard
(open, overdue and escalated tickets). NFR-6 is a speed target for such a list. Is it OK to remove NFR-6 for v1.0 and keep a
ticket list as a future feature, or do you need a list now (UR-2)?

## Answer (verbatim, Turkish)

> Evet, NFR-6'nın v1.0 kapsamından çıkarılmasını onaylıyorum. Şu an için ayrıca bir "list all tickets" ekranına ihtiyacımız yok.
> MVP'de yöneticilerin ve teknisyenlerin open, overdue ve escalated ticket'ları dashboard üzerinden takip etmesi yeterli. Requester'ların ticket'larına ID üzerinden erişmesi de mevcut ihtiyaçlarımızı karşılıyor.
> UR-2 kapsamındaki tüm ticket'ları listeleme özelliğini gelecek sürüme bırakabiliriz. NFR-6 da v1.0 gereksinimlerinden çıkarılıp gelecekteki listeleme özelliğiyle birlikte yeniden değerlendirilsin.

## Summary (English, by Sinem)

The client approves removing NFR-6 from v1.0. No "list all tickets" screen is needed now: managers and technicians follow open,
overdue and escalated tickets on the dashboard, and requesters reading their tickets by id meets current needs. A list of all
tickets for UR-2 can come in a future version, and NFR-6 is re-evaluated together with it. → CR-4 accepted (SRS 1.1.9).

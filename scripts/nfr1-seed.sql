-- HD-135 (NFR-1): 5,000 synthetic tickets for the dashboard performance test. Synthetic data only.
-- Run:   docker compose exec -T db psql -U helpdesk -d helpdesk < scripts/nfr1-seed.sql
-- Clean: DELETE FROM ticket WHERE title LIKE 'SEED-NFR1 %';   (history rows go with ON DELETE CASCADE)
DELETE FROM ticket WHERE title LIKE 'SEED-NFR1 %';

WITH s AS (
    SELECT i,
           TIMESTAMP WITH TIME ZONE '2026-12-22 06:00:00+00' - i * INTERVAL '3 minutes' AS created,
           CASE i % 10 WHEN 0 THEN 'NEW' WHEN 1 THEN 'NEW' WHEN 2 THEN 'NEW'
                       WHEN 3 THEN 'ASSIGNED' WHEN 4 THEN 'ASSIGNED' WHEN 5 THEN 'IN_PROGRESS'
                       WHEN 6 THEN 'ON_HOLD' WHEN 7 THEN 'RESOLVED' WHEN 8 THEN 'RESOLVED'
                       ELSE 'CLOSED' END AS st,
           CASE WHEN i % 5 = 0 THEN NULL
                ELSE (ARRAY['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'])[i % 4 + 1] END AS pr
    FROM generate_series(1, 5000) AS i
), t AS (
    INSERT INTO ticket (title, description, category, contact_info, requester_id, status, priority,
                        assignee_id, resolution_note, resolution_category, created_at,
                        first_responded_at, resolved_at)
    SELECT 'SEED-NFR1 ' || i, 'Synthetic ticket for the NFR-1 measurement.',
           (ARRAY['Hardware', 'Software', 'Network'])[i % 3 + 1], 'ext. 0000', 1, st, pr,
           CASE WHEN st = 'NEW' THEN NULL WHEN i % 2 = 0 THEN 2 ELSE 7 END,
           CASE WHEN st IN ('RESOLVED', 'CLOSED') THEN 'Synthetic resolution note for NFR-1.' END,
           CASE WHEN st IN ('RESOLVED', 'CLOSED') THEN 'Hardware' END,
           created,
           CASE WHEN st = 'NEW' THEN NULL ELSE created + INTERVAL '30 minutes' END,
           CASE WHEN st IN ('RESOLVED', 'CLOSED') THEN created + INTERVAL '5 hours' END
    FROM s
    RETURNING id, status, first_responded_at
)
INSERT INTO ticket_history (ticket_id, entry_index, changed_at, changed_by, field_name, old_value, new_value, reason)
SELECT id, 0, first_responded_at, 3, 'status', 'NEW', 'ASSIGNED', NULL FROM t WHERE status <> 'NEW';

SELECT status, count(*) FROM ticket WHERE title LIKE 'SEED-NFR1 %' GROUP BY status ORDER BY status;

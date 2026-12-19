-- HD-111 (D12): history entries of a ticket (TicketHistoryEntry, HD-102, SR-13).
-- One row per entry; entry_index keeps the order of the list.
CREATE TABLE ticket_history (
    ticket_id   BIGINT       NOT NULL REFERENCES ticket (id) ON DELETE CASCADE,
    entry_index INTEGER      NOT NULL,
    changed_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    changed_by  BIGINT,
    field_name  VARCHAR(50)  NOT NULL,
    old_value   VARCHAR(255),
    new_value   VARCHAR(255),
    reason      TEXT,
    PRIMARY KEY (ticket_id, entry_index)
);

-- HD-120: every ticket has a requester (fail closed, HD-101 risk); TicketService rejects it first.
ALTER TABLE ticket ALTER COLUMN requester_id SET NOT NULL;

-- HD-111 (D12, SR-20): version column for optimistic locking (@Version in Ticket).
ALTER TABLE ticket ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

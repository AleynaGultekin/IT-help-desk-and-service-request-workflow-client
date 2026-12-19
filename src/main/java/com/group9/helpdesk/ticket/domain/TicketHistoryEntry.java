package com.group9.helpdesk.ticket.domain;

import jakarta.persistence.Embeddable;
import java.time.Instant;

/** One change of a ticket field, with who changed it, why and when (SR-13, HD-102). */
@Embeddable
public record TicketHistoryEntry(
        Instant changedAt,
        Long changedBy,
        String fieldName,
        String oldValue,
        String newValue,
        String reason
) {
}

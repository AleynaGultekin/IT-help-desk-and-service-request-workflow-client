package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.ticket.domain.Status;
import java.time.Instant;

public record TicketResponse(
        String title,
        Status status,
        Instant createdAt,
        Long requesterId
) {
}

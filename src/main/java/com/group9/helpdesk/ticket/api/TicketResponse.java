package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import java.time.Instant;

public record TicketResponse(
        Long id,
        String title,
        Status status,
        Instant createdAt,
        Long requesterId,
        long version
) {

    static TicketResponse from(Ticket ticket) {
        return new TicketResponse(ticket.getId(), ticket.getTitle(), ticket.getStatus(),
                ticket.getCreatedAt(), ticket.getRequesterId(), ticket.getVersion());
    }
}

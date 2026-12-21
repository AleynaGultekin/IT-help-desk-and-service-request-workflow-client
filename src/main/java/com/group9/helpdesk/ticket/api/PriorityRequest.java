package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.ticket.domain.Priority;
import jakarta.validation.constraints.NotNull;

/** Body of POST /api/tickets/{id}/priority (SR-20, HD-121). */
public record PriorityRequest(@NotNull Priority priority, @NotNull Long version) {
}

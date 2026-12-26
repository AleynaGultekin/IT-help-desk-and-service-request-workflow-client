package com.group9.helpdesk.ticket.api;

import jakarta.validation.constraints.NotNull;

/** Body of POST /api/tickets/{id}/reopen; the domain checks the reason and the limit (SR-20, HD-121). */
public record ReopenRequest(String reason, @NotNull Long version) {
}

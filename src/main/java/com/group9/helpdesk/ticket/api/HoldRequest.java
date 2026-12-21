package com.group9.helpdesk.ticket.api;

import jakarta.validation.constraints.NotNull;

/** Body of POST /api/tickets/{id}/hold; the domain checks the reason (SR-19, SR-20, HD-134). */
public record HoldRequest(String reason, @NotNull Long version) {
}

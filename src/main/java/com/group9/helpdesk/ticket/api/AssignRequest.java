package com.group9.helpdesk.ticket.api;

import jakarta.validation.constraints.NotNull;

/** Body of POST /api/tickets/{id}/assign; version is the one the client last saw (SR-20, HD-121). */
public record AssignRequest(@NotNull Long technicianId, @NotNull Long version) {
}

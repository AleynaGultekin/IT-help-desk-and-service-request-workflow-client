package com.group9.helpdesk.ticket.api;

import jakarta.validation.constraints.NotNull;

/** Body of POST /api/tickets/{id}/resume; version is the one the client last saw (SR-20, HD-134). */
public record ResumeRequest(@NotNull Long version) {
}

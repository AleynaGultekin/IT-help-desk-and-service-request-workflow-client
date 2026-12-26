package com.group9.helpdesk.ticket.api;

import jakarta.validation.constraints.NotNull;

/** Body of POST /api/tickets/{id}/resolve; the domain checks note and category (SR-20, HD-121). */
public record ResolveRequest(String note, String resolutionCategory, @NotNull Long version) {
}

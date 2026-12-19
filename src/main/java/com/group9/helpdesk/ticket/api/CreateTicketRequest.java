package com.group9.helpdesk.ticket.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/tickets. The limits match the VARCHAR(255) columns (V1, HD-111). */
public record CreateTicketRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank String description,
        @NotBlank @Size(max = 255) String category,
        @NotBlank @Size(max = 255) String contactInfo
) {
}

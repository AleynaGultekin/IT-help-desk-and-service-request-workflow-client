package com.group9.helpdesk.ticket.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TicketCreationTest {

    @Test
    void newTicketHasStatusNewAndCreationTimeFromClock() {
        // Given
        Instant now = Instant.parse("2026-12-10T10:00:00Z");
        Clock clock = Clock.fixed(now, ZoneOffset.UTC);

        // When
        Ticket ticket = Ticket.create("Projector broken", "Projector in B-204 does not turn on",
                "Hardware", "ayse@example.com", 1L, clock);

        // Then
        assertThat(ticket.getStatus()).isEqualTo(Status.NEW);
        assertThat(ticket.getCreatedAt()).isEqualTo(now);
    }
}

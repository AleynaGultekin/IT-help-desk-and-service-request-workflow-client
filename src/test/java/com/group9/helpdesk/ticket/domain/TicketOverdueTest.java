package com.group9.helpdesk.ticket.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** SR-11, SR-14: when a ticket is overdue (base of the dashboard, D18). */
class TicketOverdueTest {

    /** Created at 10:00 Ã¢ÂÂ High: first response 14:00, resolution next day 10:00; Medium: 18:00 / 12 Dec 10:00. */
    private static final Clock CREATED = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC);
    private static final Long MANAGER_ID = 9L;

    private static Clock at(String instant) {
        return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
    }

    private Ticket newTicket() {
        return Ticket.create("Printer broken", "Printer does not work", "Hardware", "test@example.com", 1L, CREATED);
    }

    private Ticket highTicket() {
        Ticket ticket = newTicket();
        ticket.changePriority(Priority.HIGH, MANAGER_ID, Role.MANAGER, CREATED);
        return ticket;
    }

    @Test
    void unansweredHighTicketIsOverdueAfterTheFirstResponseDeadline() {
        // Given: nobody assigned the High ticket
        Ticket ticket = highTicket();

        // When
        boolean overdue = ticket.isOverdue(at("2026-12-09T14:00:01Z"));

        // Then
        assertThat(overdue).isTrue();
    }

    @Test
    void ticketWithoutPriorityUsesTheMediumDeadlines() {
        // Given: no priority yet â deadlines as for Medium (SR-14): first response 18:00
        Ticket ticket = newTicket();

        // When
        boolean overdue = ticket.isOverdue(at("2026-12-09T18:00:01Z"));

        // Then
        assertThat(overdue).isTrue();
    }

    @Test
    void ticketAnsweredOnTimeIsOverdueAfterTheResolutionDeadline() {
        // Given: assigned and started at 10:30 (first response on time), still In Progress
        Ticket ticket = highTicket();
        ticket.assign(2L, at("2026-12-09T10:30:00Z"));
        ticket.start(2L);

        // When: one second after the resolution deadline (next day 10:00)
        boolean overdue = ticket.isOverdue(at("2026-12-10T10:00:01Z"));

        // Then
        assertThat(overdue).isTrue();
    }

    @Test
    void ticketResolvedBeforeTheResolutionDeadlineIsNotOverdueLater() {
        // Given: assigned at 10:30, resolved at 16:00 (before the resolution deadline, next day 10:00)
        Ticket ticket = highTicket();
        ticket.assign(2L, at("2026-12-09T10:30:00Z"));
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the toner and cleaned the rollers.", "Hardware", at("2026-12-09T16:00:00Z"));

        // When: the clock is after the resolution deadline
        boolean overdue = ticket.isOverdue(at("2026-12-10T10:00:01Z"));

        // Then: Resolved tickets are not overdue for resolution (SR-11)
        assertThat(overdue).isFalse();
    }

    @Test
    void ticketIsNotOverdueExactlyAtTheFirstResponseDeadline() {
        // Given
        Ticket ticket = highTicket();

        // When: exactly 14:00:00 (E9)
        boolean overdue = ticket.isOverdue(at("2026-12-09T14:00:00Z"));

        // Then
        assertThat(overdue).isFalse();
    }

    @Test
    void ticketAnsweredOnTimeIsNotOverdueBeforeTheResolutionDeadline() {
        // Given: assigned at 10:30, still In Progress
        Ticket ticket = highTicket();
        ticket.assign(2L, at("2026-12-09T10:30:00Z"));
        ticket.start(2L);

        // When: later the same day, before the resolution deadline (next day 10:00)
        boolean overdue = ticket.isOverdue(at("2026-12-09T18:00:00Z"));

        // Then
        assertThat(overdue).isFalse();
    }

    @Test
    void reopenedTicketCountsItsResolutionDeadlineFromTheReopeningTime() {
        // Given: resolved at 16:00, reopened the next day at 09:00 – new resolution deadline 11 Dec 09:00 (SR-25)
        Ticket ticket = highTicket();
        ticket.assign(2L, at("2026-12-09T10:30:00Z"));
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the toner and cleaned the rollers.", "Hardware", at("2026-12-09T16:00:00Z"));
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", at("2026-12-10T09:00:00Z"));

        // When: after the old deadline (10 Dec 10:00) but before the new one
        boolean overdue = ticket.isOverdue(at("2026-12-10T10:00:01Z"));

        // Then
        assertThat(overdue).isFalse();
    }
}

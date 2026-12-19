package com.group9.helpdesk.ticket.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** SR-25 (R7, CR-1): a reopened ticket gets a new resolution deadline from the reopening time. */
class TicketReopenDeadlineTest {

    private static final Instant CREATED = Instant.parse("2026-12-09T10:00:00Z");
    private static final Instant RESOLVED = Instant.parse("2026-12-10T10:00:00Z");
    private static final Instant REOPENED = Instant.parse("2026-12-12T09:30:00Z");
    private static final DeadlineCalculator CALCULATOR = new DeadlineCalculator(at(CREATED));

    @Test
    void ticketThatWasNeverReopenedCountsFromTheCreationTime() {
        // Given: a High ticket created on 9 Dec at 10:00
        Ticket ticket = highTicket();

        // When / Then: resolution deadline = creation time + 24 h (SR-15)
        assertThat(ticket.resolutionDeadline(CALCULATOR)).isEqualTo(Instant.parse("2026-12-10T10:00:00Z"));
    }

    @Test
    void ticketWithoutPriorityCountsAsMedium() {
        // Given: a ticket without a priority, created on 9 Dec at 10:00
        Ticket ticket = newTicket();

        // When / Then: Medium resolution time, creation time + 72 h (SR-14)
        assertThat(ticket.resolutionDeadline(CALCULATOR)).isEqualTo(Instant.parse("2026-12-12T10:00:00Z"));
    }

    @Test
    void reopenedHighTicketGetsANewResolutionDeadlineFromTheReopeningTime() {
        // Given: a High ticket resolved on 10 Dec at 10:00
        Ticket ticket = resolvedHighTicket();

        // When: the owner reopens it on 12 Dec at 09:30
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", at(REOPENED));

        // Then: new resolution deadline = reopening time + 24 h (R7, SR-25)
        assertThat(ticket.resolutionDeadline(CALCULATOR)).isEqualTo(Instant.parse("2026-12-13T09:30:00Z"));
    }

    @Test
    void reopenKeepsTheOldResolutionDeadlineInTheHistory() {
        // Given: a High ticket resolved on 10 Dec at 10:00 (old deadline 10 Dec 10:00)
        Ticket ticket = resolvedHighTicket();

        // When: the owner reopens it on 12 Dec at 09:30
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", at(REOPENED));

        // Then: one entry with the old and the new deadline, by the owner, at the reopening time (SR-25, SR-13)
        assertThat(ticket.getHistory())
                .filteredOn(entry -> "resolutionDeadline".equals(entry.fieldName()))
                .containsExactly(new TicketHistoryEntry(REOPENED, 1L, "resolutionDeadline",
                        "2026-12-10T10:00:00Z", "2026-12-13T09:30:00Z", null));
    }

    @Test
    void priorityChangedAfterTheReopenCountsFromTheReopeningTime() {
        // Given: a High ticket reopened on 12 Dec at 09:30
        Ticket ticket = resolvedHighTicket();
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", at(REOPENED));

        // When: the manager makes it Critical one hour later
        ticket.changePriority(Priority.CRITICAL, 9L, Role.MANAGER, at(REOPENED.plus(Duration.ofHours(1))));

        // Then: reopening time + 8 h, not creation time + 8 h (A10)
        assertThat(ticket.resolutionDeadline(CALCULATOR)).isEqualTo(Instant.parse("2026-12-12T17:30:00Z"));
    }

    @Test
    void secondReopenCountsFromTheLatestReopen() {
        // Given: a High ticket reopened on 12 Dec, resolved again on 13 Dec at 08:00
        Ticket ticket = resolvedHighTicket();
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", at(REOPENED));
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the printer power supply.", "Hardware", at(Instant.parse("2026-12-13T08:00:00Z")));

        // When: the owner reopens it again on 14 Dec at 12:00
        ticket.reopen(1L, Role.REQUESTER, "It stopped again", at(Instant.parse("2026-12-14T12:00:00Z")));

        // Then: the deadline counts from the latest reopen (AC5)
        assertThat(ticket.resolutionDeadline(CALCULATOR)).isEqualTo(Instant.parse("2026-12-15T12:00:00Z"));
    }

    private static Ticket highTicket() {
        Ticket ticket = newTicket();
        ticket.changePriority(Priority.HIGH, 9L, Role.MANAGER, at(CREATED));
        return ticket;
    }

    private static Ticket resolvedHighTicket() {
        Ticket ticket = highTicket();
        ticket.assign(2L, at(CREATED));
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the faulty network cable.", "Hardware", at(RESOLVED));
        return ticket;
    }

    private static Ticket newTicket() {
        return Ticket.create("Printer offline", "The office printer does not respond.", "Hardware",
                "ext. 2201", 1L, at(CREATED));
    }

    private static Clock at(Instant instant) {
        return Clock.fixed(instant, ZoneOffset.UTC);
    }
}

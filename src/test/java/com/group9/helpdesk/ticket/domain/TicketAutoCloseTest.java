package com.group9.helpdesk.ticket.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Auto-close of a resolved ticket (T10, SR-26, TDD #7, HD-116). */
class TicketAutoCloseTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-17T09:00:00Z"), ZoneOffset.UTC);

    @Test
    void resolvedTicketIsClosedOneSecondAfterSevenDaysWithASystemHistoryEntry() {
        // Given: a ticket resolved on 17 Dec at 09:00
        Ticket ticket = resolvedTicket();
        int entriesBefore = ticket.getHistory().size();
        Clock tooLate = Clock.offset(CLOCK, Duration.ofDays(7).plusSeconds(1));

        // When: the system checks it 7 days and 1 second later
        boolean closed = ticket.autoCloseIfDue(tooLate);

        // Then: it is closed, with one history entry and no user (SR-26)
        assertThat(closed).isTrue();
        assertThat(ticket.getStatus()).isEqualTo(Status.CLOSED);
        assertThat(ticket.getHistory()).hasSize(entriesBefore + 1);
        assertThat(ticket.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                tooLate.instant(),
                null,
                "status",
                Status.RESOLVED.name(),
                Status.CLOSED.name(),
                Ticket.AUTO_CLOSE_REASON));
    }

    @Test
    void resolvedTicketStaysResolvedExactlySevenDaysAfterResolution() {
        // Given: a ticket resolved on 17 Dec at 09:00
        Ticket ticket = resolvedTicket();
        List<TicketHistoryEntry> historyBefore = ticket.getHistory();
        Clock sevenDaysLater = Clock.offset(CLOCK, Duration.ofDays(7));

        // When: the system checks it exactly 7 days later
        boolean closed = ticket.autoCloseIfDue(sevenDaysLater);

        // Then: it can still be reopened (SR-10), so it is not closed
        assertThat(closed).isFalse();
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
    }

    @Test
    void reopenedTicketIsNotClosedEvenIfItsOldResolutionIsMoreThanSevenDaysAgo() {
        // Given: resolved on 17 Dec, reopened on 19 Dec, so the technician works on it again
        Ticket ticket = resolvedTicket();
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working",
                Clock.offset(CLOCK, Duration.ofDays(2)));
        List<TicketHistoryEntry> historyBefore = ticket.getHistory();
        Clock tenDaysLater = Clock.offset(CLOCK, Duration.ofDays(10));

        // When: the system checks it 10 days after the old resolution
        boolean closed = ticket.autoCloseIfDue(tenDaysLater);

        // Then: only a Resolved ticket is auto-closed (SR-26)
        assertThat(closed).isFalse();
        assertThat(ticket.getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
    }

    @Test
    void ticketThatWasNeverResolvedIsNotClosed() {
        // Given: a new ticket, so there is no resolution time at all
        Ticket ticket = Ticket.create(
                "Printer broken",
                "Printer does not work",
                "Hardware",
                "test@example.com",
                1L,
                CLOCK);

        // When: the system checks it a long time later
        boolean closed = ticket.autoCloseIfDue(Clock.offset(CLOCK, Duration.ofDays(30)));

        // Then: nothing changes and no error is thrown
        assertThat(closed).isFalse();
        assertThat(ticket.getStatus()).isEqualTo(Status.NEW);
        assertThat(ticket.getHistory()).isEmpty();
    }

    @Test
    void sevenDaysCountFromTheLatestResolution() {
        // Given: resolved on 17 Dec, reopened on 19 Dec and resolved again on 20 Dec
        Ticket ticket = resolvedTicket();
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working",
                Clock.offset(CLOCK, Duration.ofDays(2)));
        ticket.start(2L);
        Clock secondResolution = Clock.offset(CLOCK, Duration.ofDays(3));
        ticket.resolve(2L, "Replaced the toner and the fuser unit.", "Hardware", secondResolution);

        // When / Then: 9 days after the first resolution it is not closed (A7, latest resolution)
        assertThat(ticket.autoCloseIfDue(Clock.offset(CLOCK, Duration.ofDays(9)))).isFalse();
        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);

        // When / Then: 7 days and 1 second after the second resolution it is closed
        assertThat(ticket.autoCloseIfDue(
                Clock.offset(secondResolution, Duration.ofDays(7).plusSeconds(1)))).isTrue();
        assertThat(ticket.getStatus()).isEqualTo(Status.CLOSED);
    }

    private Ticket resolvedTicket() {
        Ticket ticket = Ticket.create(
                "Printer broken",
                "Printer does not work",
                "Hardware",
                "test@example.com",
                1L,
                CLOCK);
        ticket.assign(2L, CLOCK);
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the faulty network cable.", "Hardware", CLOCK);
        return ticket;
    }
}

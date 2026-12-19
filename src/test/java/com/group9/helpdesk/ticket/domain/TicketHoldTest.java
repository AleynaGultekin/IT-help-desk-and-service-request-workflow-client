package com.group9.helpdesk.ticket.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Put a ticket on hold and resume it, only the assignee (T5, T6, SR-19, HD-123). */
class TicketHoldTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-19T09:00:00Z"), ZoneOffset.UTC);
    private static final Long ASSIGNEE = 2L;
    private static final String HOLD_REASON = "Waiting for the requester to send the error message";

    @Test
    void assigneePutsAnInProgressTicketOnHoldWithOneHistoryEntry() {
        // Given: a ticket the assignee is working on
        Ticket ticket = inProgressTicket();
        int entriesBefore = ticket.getHistory().size();
        Clock oneHourLater = Clock.offset(CLOCK, Duration.ofHours(1));

        // When: the assignee puts it on hold one hour later
        ticket.hold(ASSIGNEE, HOLD_REASON, oneHourLater);

        // Then: it is On Hold, with one entry for who, why and when (SR-13)
        assertThat(ticket.getStatus()).isEqualTo(Status.ON_HOLD);
        assertThat(ticket.getHistory()).hasSize(entriesBefore + 1);
        assertThat(ticket.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                oneHourLater.instant(),
                ASSIGNEE,
                "status",
                Status.IN_PROGRESS.name(),
                Status.ON_HOLD.name(),
                HOLD_REASON));
    }

    @Test
    void assigneeResumesAnOnHoldTicketWithOneHistoryEntry() {
        // Given: a ticket the assignee has put on hold
        Ticket ticket = onHoldTicket();
        int entriesBefore = ticket.getHistory().size();
        Clock nextDay = Clock.offset(CLOCK, Duration.ofDays(1));

        // When: the assignee resumes it the next day
        ticket.resume(ASSIGNEE, nextDay);

        // Then: it is In Progress again, with one entry (SR-13)
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(ticket.getHistory()).hasSize(entriesBefore + 1);
        assertThat(ticket.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                nextDay.instant(),
                ASSIGNEE,
                "status",
                Status.ON_HOLD.name(),
                Status.IN_PROGRESS.name(),
                null));
    }

    @Test
    void holdIsRejectedUnlessTheTicketIsInProgress() {
        // Given: a ticket that is assigned but not started yet
        Ticket ticket = Ticket.create("Printer broken", "Printer does not work", "Hardware",
                "test@example.com", 1L, CLOCK);
        ticket.assign(ASSIGNEE, CLOCK);
        List<TicketHistoryEntry> historyBefore = ticket.getHistory();

        // When / Then: the assignee cannot put it on hold (T5 starts only from In Progress)
        assertThatThrownBy(() -> ticket.hold(ASSIGNEE, HOLD_REASON, CLOCK))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
    }

    @Test
    void resumeIsRejectedUnlessTheTicketIsOnHold() {
        // Given: a ticket the assignee is working on
        Ticket ticket = inProgressTicket();
        List<TicketHistoryEntry> historyBefore = ticket.getHistory();

        // When / Then: it cannot be resumed, it is not On Hold (T6)
        assertThatThrownBy(() -> ticket.resume(ASSIGNEE, CLOCK))
                .isInstanceOf(InvalidTicketStateException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = 3L)
    void onlyTheAssigneeCanPutATicketOnHold(Long otherUser) {
        // Given: a ticket assigned to technician 2 and in progress
        Ticket ticket = inProgressTicket();
        List<TicketHistoryEntry> historyBefore = ticket.getHistory();

        // When / Then: another technician (or no user) cannot put it on hold (SR-19, 403)
        assertThatThrownBy(() -> ticket.hold(otherUser, HOLD_REASON, CLOCK))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = 3L)
    void onlyTheAssigneeCanResumeATicket(Long otherUser) {
        // Given: a ticket the assignee (technician 2) has put on hold
        Ticket ticket = onHoldTicket();
        List<TicketHistoryEntry> historyBefore = ticket.getHistory();

        // When / Then: another technician (or no user) cannot resume it (SR-19, 403)
        assertThatThrownBy(() -> ticket.resume(otherUser, CLOCK))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(ticket.getStatus()).isEqualTo(Status.ON_HOLD);
        assertThat(ticket.getHistory()).isEqualTo(historyBefore);
    }

    private Ticket inProgressTicket() {
        Ticket ticket = Ticket.create("Printer broken", "Printer does not work", "Hardware",
                "test@example.com", 1L, CLOCK);
        ticket.assign(ASSIGNEE, CLOCK);
        ticket.start(ASSIGNEE);
        return ticket;
    }

    private Ticket onHoldTicket() {
        Ticket ticket = inProgressTicket();
        ticket.hold(ASSIGNEE, HOLD_REASON, CLOCK);
        return ticket;
    }
}

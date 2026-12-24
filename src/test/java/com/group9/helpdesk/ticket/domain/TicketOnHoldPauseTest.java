package com.group9.helpdesk.ticket.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** CR-2 (TDD #9): time On Hold does not count towards the resolution deadline (O3, F-d). */
class TicketOnHoldPauseTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-24T09:00:00Z"), ZoneOffset.UTC);
    private static final Long ASSIGNEE = 2L;
    private static final String HOLD_REASON = "Waiting for a spare part";

    @Test
    void oneFinishedHoldMovesTheResolutionDeadlineByItsDuration() {
        // Given: a ticket in progress and its deadline without any hold
        Ticket ticket = inProgressTicket();
        Instant withoutHold = ticket.resolutionDeadline(new DeadlineCalculator(CLOCK));

        // When: it is On Hold from 10:00 to 12:00
        ticket.hold(ASSIGNEE, HOLD_REASON, at(1));
        ticket.resume(ASSIGNEE, at(3));

        // Then: the deadline moves by the two hours On Hold
        assertThat(ticket.resolutionDeadline(new DeadlineCalculator(at(4))))
                .isEqualTo(withoutHold.plus(Duration.ofHours(2)));
    }

    @Test
    void aTicketThatIsOnHoldNowCountsTheTimeUpToNow() {
        // Given: a ticket in progress and its deadline without any hold
        Ticket ticket = inProgressTicket();
        Instant withoutHold = ticket.resolutionDeadline(new DeadlineCalculator(CLOCK));

        // When: it has been On Hold since 10:00 and it is 14:00 now
        ticket.hold(ASSIGNEE, HOLD_REASON, at(1));

        // Then: the four hours so far do not count
        assertThat(ticket.resolutionDeadline(new DeadlineCalculator(at(5))))
                .isEqualTo(withoutHold.plus(Duration.ofHours(4)));
    }

    private static Ticket inProgressTicket() {
        Ticket ticket = Ticket.create("Projector in B-204 is broken", "It does not turn on.", "Hardware",
                "ext. 2204", 1L, CLOCK);
        ticket.assign(ASSIGNEE, CLOCK);
        ticket.start(ASSIGNEE);
        return ticket;
    }

    private static Clock at(int hoursAfterStart) {
        return Clock.offset(CLOCK, Duration.ofHours(hoursAfterStart));
    }
}

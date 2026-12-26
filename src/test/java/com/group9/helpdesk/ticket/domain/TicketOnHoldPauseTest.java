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

    @Test
    void aHoldBeforeAReopenDoesNotMoveTheNewDeadline() {
        // Given: On Hold from 10:00 to 12:00, resolved at 13:00, then reopened by the requester (F-d)
        Ticket ticket = inProgressTicket();
        ticket.hold(ASSIGNEE, HOLD_REASON, at(1));
        ticket.resume(ASSIGNEE, at(3));
        ticket.resolve(ASSIGNEE, "Replaced the lamp; tested with a laptop", "Hardware", at(4));
        Clock reopenedAt = at(5);
        ticket.reopen(1L, Role.REQUESTER, "The projector is still dark", reopenedAt);

        // When / Then: the new deadline starts at the reopen and the old hold does not count
        Instant fromReopen = new DeadlineCalculator(CLOCK)
                .resolutionDeadline(ticket.effectivePriority(), reopenedAt.instant());
        assertThat(ticket.resolutionDeadline(new DeadlineCalculator(at(6))))
                .isEqualTo(fromReopen.plus(Duration.ofHours(0)));
    }

    @Test
    void highTicketPastTheOriginalButNotTheAdjustedDeadlineIsNotEscalated() {
        // Given: High ticket created and assigned at 09:00 (24 h to resolve), On Hold 10:00 – 12:00
        Ticket ticket = inProgressTicket();
        ticket.changePriority(Priority.HIGH, 3L, Role.MANAGER, CLOCK);
        ticket.hold(ASSIGNEE, HOLD_REASON, at(1));
        ticket.resume(ASSIGNEE, at(3));

        // When: the check runs after the original deadline (25 Dec 09:00), before the adjusted one (11:00)
        ticket.checkEscalation(at(25));

        // Then: the two hours On Hold do not count (CR-2, escalation uses the adjusted deadline)
        assertThat(ticket.isEscalated()).isEqualTo(false);
    }

    @Test
    void twoHoldsAreAddedUp() {
        // Given: a ticket in progress and its deadline without any hold
        Ticket ticket = inProgressTicket();
        Instant withoutHold = ticket.resolutionDeadline(new DeadlineCalculator(CLOCK));

        // When: On Hold 10:00 – 11:00 and again 13:00 – 15:00
        ticket.hold(ASSIGNEE, HOLD_REASON, at(1));
        ticket.resume(ASSIGNEE, at(2));
        ticket.hold(ASSIGNEE, HOLD_REASON, at(4));
        ticket.resume(ASSIGNEE, at(6));

        // Then: both holds count
        assertThat(ticket.resolutionDeadline(new DeadlineCalculator(at(7))))
                .isEqualTo(withoutHold.plus(Duration.ofHours(3)));
    }

    @Test
    void ticketIsNotOverdueAtTheExactAdjustedDeadline() {
        // Given: On Hold 10:00 – 12:00, so the deadline moved by two hours (E9)
        Ticket ticket = inProgressTicket();
        ticket.hold(ASSIGNEE, HOLD_REASON, at(1));
        ticket.resume(ASSIGNEE, at(3));
        Instant adjusted = ticket.resolutionDeadline(new DeadlineCalculator(at(4)));

        // When / Then: exactly at the adjusted deadline, and one second later
        assertThat(ticket.isOverdue(Clock.fixed(adjusted, ZoneOffset.UTC))).isEqualTo(false);
        assertThat(ticket.isOverdue(Clock.fixed(adjusted.plusSeconds(1), ZoneOffset.UTC))).isEqualTo(true);
    }

    @Test
    void reassigningAnOnHoldTicketEndsThePause() {
        // Given: a ticket in progress and its deadline without any hold
        Ticket ticket = inProgressTicket();
        Instant withoutHold = ticket.resolutionDeadline(new DeadlineCalculator(CLOCK));

        // When: On Hold from 10:00, and the manager reassigns it to technician 4 at 12:00 (HD-94 allow list)
        ticket.hold(ASSIGNEE, HOLD_REASON, at(1));
        ticket.assign(4L, at(3));

        // Then: the pause ends at the reassignment; at 14:00 only the two hours On Hold count
        assertThat(ticket.resolutionDeadline(new DeadlineCalculator(at(5))))
                .isEqualTo(withoutHold.plus(Duration.ofHours(2)));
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

    @Test
    void reassignmentFromOnHoldRecordsTheManagerAsChangedBy() {
        // Given: a ticket On Hold since 10:00
        Ticket ticket = inProgressTicket();
        ticket.hold(ASSIGNEE, HOLD_REASON, at(1));

        // When: manager 3 reassigns it to technician 4 at 12:00 (DEF-9, HD-167)
        ticket.assign(4L, 3L, at(3));

        // Then: the ON_HOLD -> ASSIGNED entry names the manager
        assertThat(ticket.getHistory()).last().satisfies(entry -> {
            assertThat(entry.newValue()).isEqualTo("ASSIGNED");
            assertThat(entry.changedBy()).isEqualTo(3L);
        });
    }
}

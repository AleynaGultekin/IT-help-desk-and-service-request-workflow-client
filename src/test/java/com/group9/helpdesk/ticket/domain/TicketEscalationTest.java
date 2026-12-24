package com.group9.helpdesk.ticket.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** CR-1 part 2b: escalations recorded in the history (SR-21 â SR-24, D16). */
class TicketEscalationTest {

    /** Created at 10:00 â High: first response 14:00, resolution next day 10:00. */
    private static final Clock CREATED = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC);
    private static final Long MANAGER_ID = 9L;

    private static Clock at(String instant) {
        return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
    }

    @Test
    void latestEscalationNamesTheMissedDeadlineAndItsTime() {
        // Given: a High ticket nobody assigned, checked one second after its first-response deadline (HD-152, AC1)
        Ticket ticket = highTicket();
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));

        // When / Then: the latest escalation names the missed deadline and the time it was recorded
        assertThat(ticket.latestEscalation()).hasValueSatisfying(entry -> {
            assertThat(entry.newValue()).isEqualTo("FIRST_RESPONSE");
            assertThat(entry.changedAt()).isEqualTo(Instant.parse("2026-12-09T14:00:01Z"));
        });
    }

    @Test
    void latestEscalationIsTheMostRecentOneAfterTwoEscalations() {
        // Given: escalated for the first response at 14:00:01, assigned late, then the resolution deadline
        // (next day 10:00) is missed too (HD-152, AC4)
        Ticket ticket = highTicket();
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));
        ticket.assign(2L, at("2026-12-09T15:00:00Z"));
        ticket.start(2L);
        ticket.checkEscalation(at("2026-12-10T10:00:01Z"));

        // When / Then: the latest escalation is the resolution one, with its own time
        assertThat(ticket.latestEscalation()).hasValueSatisfying(entry -> {
            assertThat(entry.newValue()).isEqualTo("RESOLUTION");
            assertThat(entry.changedAt()).isEqualTo(Instant.parse("2026-12-10T10:00:01Z"));
        });
    }

    private Ticket highTicket() {
        Ticket ticket = Ticket.create("Printer broken", "Printer does not work", "Hardware", "test@example.com", 1L, CREATED);
        ticket.changePriority(Priority.HIGH, MANAGER_ID, Role.MANAGER, CREATED);
        return ticket;
    }

    @Test
    void reopenedHighTicketIsNotEscalatedBeforeItsNewResolutionDeadline() {
        // Given: a High ticket (resolution 24 h) resolved in time, reopened after its original deadline
        Ticket ticket = Ticket.create("Projector broken", "Projector in B-204 does not turn on",
                "Hardware", "ayse@example.com", 1L, CREATED);
        ticket.changePriority(Priority.HIGH, 3L, Role.MANAGER, CREATED);
        ticket.assign(2L, CREATED);
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the projector lamp in B-204", "Hardware", at("2026-12-09T12:00:00Z"));
        ticket.reopen(1L, Role.REQUESTER, "The projector is still dark", at("2026-12-11T10:00:00Z"));

        // When: the check runs after the original deadline (10 Dec 10:00), before the new one (12 Dec 10:00)
        ticket.checkEscalation(at("2026-12-11T11:00:00Z"));

        // Then: the new deadline from the reopen applies (SR-25), so no escalation yet
        assertThat(ticket.isEscalated()).isFalse();
    }

    @Test
    void missedNewResolutionDeadlineAfterAReopenIsEscalatedAgain() {
        // Given: a High ticket escalated for its first resolution deadline, then resolved and reopened
        Ticket ticket = Ticket.create("Projector broken", "Projector in B-204 does not turn on",
                "Hardware", "ayse@example.com", 1L, CREATED);
        ticket.changePriority(Priority.HIGH, 3L, Role.MANAGER, CREATED);
        ticket.assign(2L, CREATED);
        ticket.start(2L);
        ticket.checkEscalation(at("2026-12-10T10:00:01Z"));
        ticket.resolve(2L, "Replaced the projector lamp in B-204", "Hardware", at("2026-12-10T12:00:00Z"));
        ticket.reopen(1L, Role.REQUESTER, "The projector is still dark", at("2026-12-11T10:00:00Z"));

        // When: the check runs 1 s after the new resolution deadline (12 Dec 10:00)
        ticket.checkEscalation(at("2026-12-12T10:00:01Z"));

        // Then: the new deadline is a different deadline (SR-25), so the ticket is escalated again
        assertThat(ticket.isEscalated()).isTrue();
    }

    @Test
    void unansweredHighTicketIsEscalatedForTheFirstResponse() {
        // Given: nobody assigned the High ticket
        Ticket ticket = highTicket();

        // When: the check runs one second after the first-response deadline
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));

        // Then: one escalation entry in the D16 format, and the ticket is escalated
        assertThat(ticket.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                Instant.parse("2026-12-09T14:00:01Z"), null, "escalation", null, "FIRST_RESPONSE", "HIGH"));
        assertThat(ticket.isEscalated()).isTrue();
    }

    @Test
    void secondCheckDoesNotAddASecondEntryForTheSameDeadline() {
        // Given: escalated for the first response at 14:00:01
        Ticket ticket = highTicket();
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));

        // When: the check runs again an hour later
        ticket.checkEscalation(at("2026-12-09T15:00:00Z"));

        // Then: still one escalation entry (A8: once per deadline type)
        assertThat(ticket.getHistory()).filteredOn(entry -> "escalation".equals(entry.fieldName())).hasSize(1);
    }

    @Test
    void highTicketStillInProgressIsEscalatedForTheResolution() {
        // Given: assigned and started at 10:30 (first response on time), still In Progress
        Ticket ticket = highTicket();
        ticket.assign(2L, at("2026-12-09T10:30:00Z"));
        ticket.start(2L);

        // When: the check runs one second after the resolution deadline (next day 10:00)
        ticket.checkEscalation(at("2026-12-10T10:00:01Z"));

        // Then
        assertThat(ticket.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                Instant.parse("2026-12-10T10:00:01Z"), null, "escalation", null, "RESOLUTION", "HIGH"));
    }

    @Test
    void mediumTicketIsNeverEscalated() {
        // Given: a Medium ticket nobody assigned (first-response deadline 18:00)
        Ticket ticket = Ticket.create("Mouse broken", "Mouse does not work", "Hardware", "test@example.com", 1L, CREATED);
        ticket.changePriority(Priority.MEDIUM, MANAGER_ID, Role.MANAGER, CREATED);

        // When
        ticket.checkEscalation(at("2026-12-09T18:00:01Z"));

        // Then (E1)
        assertThat(ticket.isEscalated()).isFalse();
    }

    @Test
    void ticketWithoutPriorityIsNotEscalated() {
        // Given: no priority yet – counts as Medium (SR-14), and Medium is never escalated (E1)
        Ticket ticket = Ticket.create("Mouse broken", "Mouse does not work", "Hardware", "test@example.com", 1L, CREATED);

        // When
        ticket.checkEscalation(at("2026-12-10T10:00:01Z"));

        // Then
        assertThat(ticket.isEscalated()).isFalse();
    }

    @Test
    void highTicketIsNotEscalatedBeforeItsDeadline() {
        // Given
        Ticket ticket = highTicket();

        // When: exactly at the first-response deadline (E9)
        ticket.checkEscalation(at("2026-12-09T14:00:00Z"));

        // Then
        assertThat(ticket.isEscalated()).isFalse();
    }

    @Test
    void managerRemovesTheEscalationWithAReason() {
        // Given: escalated for the first response at 14:00:01
        Ticket ticket = highTicket();
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));

        // When: the manager removes the flag at 14:30
        ticket.removeEscalation(MANAGER_ID, Role.MANAGER, "Technician is on the way", at("2026-12-09T14:30:00Z"));

        // Then: a removal entry (D16) and the ticket is no longer escalated
        assertThat(ticket.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                Instant.parse("2026-12-09T14:30:00Z"), MANAGER_ID, "escalation", "FIRST_RESPONSE", "REMOVED", "Technician is on the way"));
        assertThat(ticket.isEscalated()).isFalse();
    }

    @Test
    void removedEscalationIsNotAddedAgainForTheSameDeadline() {
        // Given: escalated at 14:00:01, removed by the manager at 14:30
        Ticket ticket = highTicket();
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));
        ticket.removeEscalation(MANAGER_ID, Role.MANAGER, "Technician is on the way", at("2026-12-09T14:30:00Z"));

        // When: the check runs again at 15:00
        ticket.checkEscalation(at("2026-12-09T15:00:00Z"));

        // Then: not escalated again for the first response (A8)
        assertThat(ticket.isEscalated()).isFalse();
    }

    @Test
    void technicianCannotRemoveTheEscalation() {
        // Given: escalated at 14:00:01
        Ticket ticket = highTicket();
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));

        // When / Then: 403 and the ticket stays escalated
        assertThatThrownBy(() -> ticket.removeEscalation(2L, Role.TECHNICIAN, "I am on it", at("2026-12-09T14:30:00Z")))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(ticket.isEscalated()).isTrue();
    }

    @Test
    void resolvedTicketIsNoLongerEscalated() {
        // Given: escalated at 14:00:01, then assigned, started and resolved
        Ticket ticket = highTicket();
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));
        ticket.assign(2L, at("2026-12-09T14:30:00Z"));
        ticket.start(2L);

        // When
        ticket.resolve(2L, "Replaced the toner and cleaned the rollers.", "Hardware", at("2026-12-09T16:00:00Z"));

        // Then: the flag ends with the resolution (SR-24)
        assertThat(ticket.isEscalated()).isFalse();
    }

    @Test
    void oldEscalationDoesNotComeBackAfterAReopen() {
        // Given: escalated at 14:00:01, then resolved at 16:00
        Ticket ticket = highTicket();
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));
        ticket.assign(2L, at("2026-12-09T14:30:00Z"));
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the toner and cleaned the rollers.", "Hardware", at("2026-12-09T16:00:00Z"));

        // When: the requester reopens it the next day
        ticket.reopen(1L, Role.REQUESTER, "Printer is still not working", at("2026-12-10T09:00:00Z"));

        // Then: the escalation ended with the first resolution (D17, A9)
        assertThat(ticket.isEscalated()).isFalse();
    }

    @Test
    void lateFirstResponseEscalationDoesNotComeBackAfterAReopen() {
        // Given: High ticket, first response missed (14:00) and escalated, assigned late, resolved, reopened
        Ticket ticket = Ticket.create("Projector broken", "Projector in B-204 does not turn on",
                "Hardware", "ayse@example.com", 1L, at("2026-12-09T10:00:00Z"));
        ticket.changePriority(Priority.HIGH, 3L, Role.MANAGER, at("2026-12-09T10:00:00Z"));
        ticket.checkEscalation(at("2026-12-09T14:00:01Z"));
        ticket.assign(2L, at("2026-12-09T15:00:00Z"));
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the projector lamp in B-204", "Hardware", at("2026-12-09T16:00:00Z"));
        ticket.reopen(1L, Role.REQUESTER, "The projector is still dark", at("2026-12-10T09:00:00Z"));

        // When: the check runs right after the reopen, long before the new resolution deadline
        ticket.checkEscalation(at("2026-12-10T09:00:01Z"));

        // Then: the old first-response escalation does not come back (A9)
        assertThat(ticket.isEscalated()).isFalse();
    }
}

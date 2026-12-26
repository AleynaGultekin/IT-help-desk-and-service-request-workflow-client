package com.group9.helpdesk.ticket.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** DashboardService with a mocked repository and a fixed Clock (HD-128). */
class DashboardServiceTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-09T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(CREATED_AT, ZoneOffset.UTC);
    private static final Long REQUESTER_ID = 1L;
    private static final Long TECHNICIAN_ID = 2L;
    private static final Long MANAGER_ID = 3L;

    private final TicketRepository repository = mock(TicketRepository.class);
    private final DashboardService service = new DashboardService(repository, CLOCK);

    @Test
    void managerSeesNewAndAssignedTicketsButNotResolvedOnesInTheOpenList() {
        // Given: ticket 1 New, ticket 2 Assigned, ticket 3 Resolved (AC1)
        Ticket newTicket = ticket(1L, "Printer is offline");
        Ticket assigned = ticket(2L, "Projector in B-204 is broken");
        assigned.assign(TECHNICIAN_ID, CLOCK);
        Ticket resolved = ticket(3L, "Mouse does not work");
        resolved.assign(TECHNICIAN_ID, CLOCK);
        resolved.start(TECHNICIAN_ID);
        resolved.resolve(TECHNICIAN_ID, "Replaced the mouse with a new one", "Hardware", CLOCK);
        when(repository.findByStatusIn(any())).thenReturn(List.of(newTicket, assigned, resolved));

        // When: the manager opens the dashboard
        Dashboard dashboard = service.forUser(MANAGER_ID, Role.MANAGER);

        // Then: the open list holds tickets 1 and 2 only
        assertThat(dashboard.open())
                .extracting(DashboardTicket::id)
                .containsExactly(1L, 2L);
    }

    @Test
    void technicianSeesOnlyTicketsAssignedToHim() {
        // Given: ticket 2 assigned to technician 2, ticket 4 assigned to technician 7 (AC2, SR-12)
        Ticket own = ticket(2L, "Projector in B-204 is broken");
        own.assign(TECHNICIAN_ID, CLOCK);
        Ticket other = ticket(4L, "Laptop does not start");
        other.assign(7L, CLOCK);
        when(repository.findByStatusIn(any())).thenReturn(List.of(own, other));

        // When: technician 2 opens the dashboard
        Dashboard dashboard = service.forUser(TECHNICIAN_ID, Role.TECHNICIAN);

        // Then: he sees only ticket 2
        assertThat(dashboard.open())
                .extracting(DashboardTicket::id)
                .containsExactly(2L);
    }

    @Test
    void overdueListHoldsOnlyTicketsThatAreOverdueAtTheTimeOfTheRequest() {
        // Given: ticket 1 High (response deadline 14:00), ticket 2 without priority = Medium (18:00), both unanswered (AC3, SR-11, SR-14)
        Ticket high = ticket(1L, "Network down in lab C-101");
        high.changePriority(Priority.HIGH, MANAGER_ID, Role.MANAGER, CLOCK);
        Ticket medium = ticket(2L, "Printer is offline");
        when(repository.findByStatusIn(any())).thenReturn(List.of(high, medium));
        Clock requestTime = Clock.fixed(Instant.parse("2026-12-09T14:00:01Z"), ZoneOffset.UTC);
        DashboardService serviceAtRequestTime = new DashboardService(repository, requestTime);

        // When: the manager opens the dashboard at the request time
        Dashboard dashboard = serviceAtRequestTime.forUser(MANAGER_ID, Role.MANAGER);

        // Then: only ticket 1 is overdue
        assertThat(dashboard.overdue())
                .extracting(DashboardTicket::id)
                .containsExactly(1L);
    }

    @Test
    void escalatedListHoldsOnlyTheOpenTicketsThatAreEscalated() {
        // Given: ticket 1 High and ticket 2 Medium, both unanswered; the escalation check runs 1 s after 14:00 (AC4, SR-21, SR-23)
        Ticket high = ticket(1L, "Network down in lab C-101");
        high.changePriority(Priority.HIGH, MANAGER_ID, Role.MANAGER, CLOCK);
        Ticket medium = ticket(2L, "Printer is offline");
        Clock checkTime = Clock.fixed(Instant.parse("2026-12-09T14:00:01Z"), ZoneOffset.UTC);
        high.checkEscalation(checkTime);
        medium.checkEscalation(checkTime);
        when(repository.findByStatusIn(any())).thenReturn(List.of(high, medium));

        // When: the manager opens the dashboard
        Dashboard dashboard = service.forUser(MANAGER_ID, Role.MANAGER);

        // Then: only ticket 1 is in the escalated list
        assertThat(dashboard.escalated())
                .extracting(DashboardTicket::id)
                .containsExactly(1L);
    }

    @Test
    void eachDashboardTicketShowsItsFieldsWithMediumPriorityWhenNoneIsSet() {
        // Given: ticket 1 New, created at 10:00 without a priority (AC5, SR-14, SR-15)
        Ticket printer = ticket(1L, "Printer is offline");
        when(repository.findByStatusIn(any())).thenReturn(List.of(printer));

        // When: the manager opens the dashboard
        Dashboard dashboard = service.forUser(MANAGER_ID, Role.MANAGER);

        // Then: the item shows id, title, status, Medium priority and the Medium resolution deadline
        assertThat(dashboard.open()).containsExactly(new DashboardTicket(
                1L, "Printer is offline", Status.NEW, Priority.MEDIUM, Instant.parse("2026-12-12T10:00:00Z"), null, null));
    }

    @Test
    void requesterCannotOpenTheDashboard() {
        // Given: one open ticket (AC6, SR-12)
        when(repository.findByStatusIn(any())).thenReturn(List.of(ticket(1L, "Printer is offline")));

        // When / Then: a requester is rejected
        assertThatThrownBy(() -> service.forUser(REQUESTER_ID, Role.REQUESTER))
                .isInstanceOf(TransitionNotPermittedException.class);
    }

    @Test
    void userWithoutARoleCannotOpenTheDashboard() {
        // Given: one open ticket (allow list: only MANAGER and TECHNICIAN, fail closed)
        when(repository.findByStatusIn(any())).thenReturn(List.of(ticket(1L, "Printer is offline")));

        // When / Then: a missing role is rejected like an unknown one
        assertThatThrownBy(() -> service.forUser(REQUESTER_ID, null))
                .isInstanceOf(TransitionNotPermittedException.class);
    }

    @Test
    void technicianWithoutAKnownIdIsRejectedInsteadOfSeeingUnassignedTickets() {
        // Given: one unassigned ticket (assigneeId is null) – Aleyna's review of #101
        when(repository.findByStatusIn(any())).thenReturn(List.of(ticket(1L, "Printer is offline")));

        // When / Then: a technician whose id is unknown is rejected (fail closed, as in HD-101)
        assertThatThrownBy(() -> service.forUser(null, Role.TECHNICIAN))
                .isInstanceOf(TransitionNotPermittedException.class);
    }

    @Test
    void escalatedTicketShowsTheMissedDeadlineAndTheEscalationTime() {
        // Given: a High ticket escalated for its first response at 14:00:01 (HD-152, AC1, SR-23)
        Ticket escalated = ticket(5L, "Server room is too hot");
        escalated.changePriority(Priority.HIGH, MANAGER_ID, Role.MANAGER, CLOCK);
        escalated.checkEscalation(Clock.fixed(Instant.parse("2026-12-09T14:00:01Z"), ZoneOffset.UTC));
        when(repository.findByStatusIn(any())).thenReturn(List.of(escalated));

        // When: the manager opens the dashboard
        Dashboard dashboard = service.forUser(MANAGER_ID, Role.MANAGER);

        // Then: its escalated item names the missed deadline and the time of the escalation
        assertThat(dashboard.escalated()).singleElement().satisfies(item -> {
            assertThat(item.escalationReason()).isEqualTo("FIRST_RESPONSE");
            assertThat(item.escalatedAt()).isEqualTo(Instant.parse("2026-12-09T14:00:01Z"));
        });
    }

    private Ticket ticket(Long id, String title) {
        Ticket ticket = Ticket.create(title, "It does not work.", "Hardware", "ext. 2204", REQUESTER_ID, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", id);
        return ticket;
    }
}

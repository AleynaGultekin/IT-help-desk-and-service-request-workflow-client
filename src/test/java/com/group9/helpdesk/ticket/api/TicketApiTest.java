package com.group9.helpdesk.ticket.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.config.SecurityConfig;
import com.group9.helpdesk.ticket.domain.InvalidTicketInputException;
import com.group9.helpdesk.ticket.domain.InvalidTicketStateException;
import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.service.TicketNotFoundException;
import com.group9.helpdesk.ticket.service.TicketService;
import java.time.Clock;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Ticket API (create, read, error mapping), with the service mocked (HD-120). */
@WebMvcTest(TicketController.class)
@Import({SecurityConfig.class, DemoUsersConfig.class, FixedClockTestConfig.class})
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class TicketApiTest {

    private static final Clock CLOCK = Clock.fixed(FixedClockTestConfig.NOW, ZoneOffset.UTC);

    private static final String VALID_BODY = """
            {"title": "Projector in B-204 is broken", "description": "It does not turn on.",
             "category": "Hardware", "contactInfo": "ext. 2204"}
            """;

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    TicketService ticketService;

    @Test
    void storedTicketIsReturnedById() {
        // Given: ticket 1 exists
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.getFor(1L, 1L, Role.REQUESTER)).willReturn(ticket);

        // When / Then: the requester reads it
        assertThat(mvc.get().uri("/api/tickets/1").with(httpBasic("requester", "test-requester")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void unknownIdGives404WithProblemDetail() {
        // Given: no ticket 999
        given(ticketService.getFor(999L, 1L, Role.REQUESTER)).willThrow(new TicketNotFoundException(999L));

        // When / Then
        assertThat(mvc.get().uri("/api/tickets/999").with(httpBasic("requester", "test-requester")))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson().extractingPath("$.detail").isEqualTo("Ticket 999 not found.");
    }

    @Test
    void createdTicketHasALocationHeaderWithItsId() {
        // Given: the service stores the ticket with id 42
        given(ticketService.create(any(Ticket.class))).willAnswer(call -> {
            Ticket stored = call.getArgument(0);
            ReflectionTestUtils.setField(stored, "id", 42L);
            return stored;
        });

        // When / Then: the requester creates a ticket
        assertThat(mvc.post().uri("/api/tickets").with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .hasStatus(HttpStatus.CREATED)
                .headers().hasValue("Location", "/api/tickets/42");
    }

    @Test
    void titleLongerThan255CharactersIsRejectedWith400AndFieldName() {
        // Given: the service would store anything it gets
        given(ticketService.create(any(Ticket.class))).willAnswer(call -> call.getArgument(0));
        String body = """
                {"title": "%s", "description": "It does not turn on.",
                 "category": "Hardware", "contactInfo": "ext. 2204"}
                """.formatted("a".repeat(256));

        // When / Then
        assertThat(mvc.post().uri("/api/tickets").with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON).content(body))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.errors.title").isNotNull();
    }

    @Test
    void createByUnknownUserGives403WithProblemDetail() {
        // Given: the service refuses the ticket (no known requester)
        given(ticketService.create(any(Ticket.class)))
                .willThrow(new TransitionNotPermittedException("Only a known requester can create a ticket."));

        // When / Then
        assertThat(mvc.post().uri("/api/tickets").with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .hasStatus(HttpStatus.FORBIDDEN)
                .bodyJson().extractingPath("$.detail").isEqualTo("Only a known requester can create a ticket.");
    }

    @Test
    void managerAssignsATechnician() {
        // Given: ticket 1 exists in version 0
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.assign(1L, 2L, 3L, 0L)).willReturn(ticket);

        // When / Then: the manager assigns technician 2
        assertThat(mvc.post().uri("/api/tickets/1/assign").with(httpBasic("manager", "test-manager"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"technicianId": 2, "version": 0}
                        """))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void technicianCannotAssignAndTheServiceIsNotCalled() {
        // Given: the service would assign if it were called
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.assign(1L, 2L, 3L, 0L)).willReturn(ticket);

        // When / Then: a technician tries to assign (manager only, coarse role check)
        assertThat(mvc.post().uri("/api/tickets/1/assign").with(httpBasic("technician", "test-technician"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"technicianId": 2, "version": 0}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN);
        verify(ticketService, never()).assign(anyLong(), anyLong(), anyLong(), anyLong());
    }

    @Test
    void assignInWrongStateGives409WithProblemDetail() {
        // Given: ticket 1 is closed, so the domain refuses the assignment
        given(ticketService.assign(1L, 2L, 3L, 0L))
                .willThrow(new InvalidTicketStateException("Ticket 1 is CLOSED and cannot be assigned."));

        // When / Then
        assertThat(mvc.post().uri("/api/tickets/1/assign").with(httpBasic("manager", "test-manager"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"technicianId": 2, "version": 0}
                        """))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.detail").isEqualTo("Ticket 1 is CLOSED and cannot be assigned.");
    }

    @Test
    void invalidInputGives400WithProblemDetail() {
        // Given: the domain rejects the input
        given(ticketService.assign(1L, 2L, 3L, 0L))
                .willThrow(new InvalidTicketInputException("Technician id is required."));

        // When / Then
        assertThat(mvc.post().uri("/api/tickets/1/assign").with(httpBasic("manager", "test-manager"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"technicianId": 2, "version": 0}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.detail").isEqualTo("Technician id is required.");
    }

    @Test
    void outdatedVersionGives409WithProblemDetail() {
        // Given: someone else changed ticket 1 after the manager loaded it (SR-20)
        given(ticketService.assign(1L, 3L, 3L, 0L)).willThrow(new OptimisticLockingFailureException(
                "Ticket 1 was changed by someone else; reload it and try again."));

        // When / Then
        assertThat(mvc.post().uri("/api/tickets/1/assign").with(httpBasic("manager", "test-manager"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"technicianId": 3, "version": 0}
                        """))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.detail")
                .isEqualTo("Ticket 1 was changed by someone else; reload it and try again.");
    }

    @Test
    void assignedTechnicianStartsWork() {
        // Given: ticket 1 is assigned to technician 2 (demo user id), version 1
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.start(1L, 2L, 1L)).willReturn(ticket);

        // When / Then: the technician starts work
        assertThat(mvc.post().uri("/api/tickets/1/start").with(httpBasic("technician", "test-technician"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"version": 1}
                        """))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void managerCannotStartWorkAndTheServiceIsNotCalled() {
        // When / Then: only a technician may start work (coarse role check)
        assertThat(mvc.post().uri("/api/tickets/1/start").with(httpBasic("manager", "test-manager"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"version": 1}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN);
        verify(ticketService, never()).start(anyLong(), anyLong(), anyLong());
    }

    @Test
    void technicianResolvesWithNoteAndCategory() {
        // Given: ticket 1 is in progress with technician 2, version 2
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.resolve(1L, 2L, "Replaced the lamp and tested it.", "Hardware", 2L))
                .willReturn(ticket);

        // When / Then: the technician resolves it
        assertThat(mvc.post().uri("/api/tickets/1/resolve").with(httpBasic("technician", "test-technician"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"note": "Replaced the lamp and tested it.", "resolutionCategory": "Hardware",
                         "version": 2}
                        """))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void requesterCannotResolveAndTheServiceIsNotCalled() {
        // When / Then: only a technician may resolve (coarse role check)
        assertThat(mvc.post().uri("/api/tickets/1/resolve").with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"note": "Replaced the lamp and tested it.", "resolutionCategory": "Hardware",
                         "version": 2}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN);
        verify(ticketService, never()).resolve(anyLong(), anyLong(), any(), any(), anyLong());
    }

    @Test
    void requesterReopensWithAReason() {
        // Given: ticket 1 is resolved, version 3
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.reopen(1L, 1L, Role.REQUESTER, "The projector still does not turn on.", 3L))
                .willReturn(ticket);

        // When / Then: the requester reopens it; user id and role come from the login
        assertThat(mvc.post().uri("/api/tickets/1/reopen").with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"reason": "The projector still does not turn on.", "version": 3}
                        """))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void technicianCannotReopenAndTheServiceIsNotCalled() {
        // When / Then: only the requester or a manager may reopen (coarse role check)
        assertThat(mvc.post().uri("/api/tickets/1/reopen").with(httpBasic("technician", "test-technician"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"reason": "The projector still does not turn on.", "version": 3}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN);
        verify(ticketService, never()).reopen(anyLong(), anyLong(), any(), any(), anyLong());
    }

    @Test
    void managerChangesThePriority() {
        // Given: ticket 1 in version 0
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.changePriority(1L, Priority.HIGH, 3L, Role.MANAGER, 0L)).willReturn(ticket);

        // When / Then: the manager sets HIGH; user id and role come from the login
        assertThat(mvc.post().uri("/api/tickets/1/priority").with(httpBasic("manager", "test-manager"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"priority": "HIGH", "version": 0}
                        """))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void requesterCannotChangeThePriorityAndTheServiceIsNotCalled() {
        // When / Then: only a manager may set the priority (coarse role check)
        assertThat(mvc.post().uri("/api/tickets/1/priority").with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"priority": "HIGH", "version": 0}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN);
        verify(ticketService, never()).changePriority(anyLong(), any(), anyLong(), any(), anyLong());
    }

    @Test
    void assignedTechnicianPutsTicketOnHold() {
        // Given: ticket 1 is in progress with technician 2, version 2
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.hold(1L, 2L, "Waiting for a spare part.", 2L)).willReturn(ticket);

        // When / Then: the technician puts it on hold
        assertThat(mvc.post().uri("/api/tickets/1/hold").with(httpBasic("technician", "test-technician"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"reason": "Waiting for a spare part.", "version": 2}
                        """))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void managerCannotPutTicketOnHoldAndTheServiceIsNotCalled() {
        // When / Then: only a technician may put a ticket on hold (coarse role check)
        assertThat(mvc.post().uri("/api/tickets/1/hold").with(httpBasic("manager", "test-manager"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"reason": "Waiting for a spare part.", "version": 2}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN);
        verify(ticketService, never()).hold(anyLong(), anyLong(), any(), anyLong());
    }

    @Test
    void assignedTechnicianResumesWork() {
        // Given: ticket 1 is on hold with technician 2, version 3
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        given(ticketService.resume(1L, 2L, 3L)).willReturn(ticket);

        // When / Then: the technician resumes work
        assertThat(mvc.post().uri("/api/tickets/1/resume").with(httpBasic("technician", "test-technician"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"version": 3}
                        """))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void requesterCannotResumeAndTheServiceIsNotCalled() {
        // When / Then: only a technician may resume (coarse role check)
        assertThat(mvc.post().uri("/api/tickets/1/resume").with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"version": 3}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN);
        verify(ticketService, never()).resume(anyLong(), anyLong(), anyLong());
    }

    @Test
    void roleDenied403IsAProblemDetail() {
        // When / Then: a technician calls a manager-only endpoint; the 403 is a ProblemDetail (D1)
        assertThat(mvc.post().uri("/api/tickets/1/assign").with(httpBasic("technician", "test-technician"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"technicianId": 2, "version": 0}
                        """))
                .hasStatus(HttpStatus.FORBIDDEN)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.detail").isEqualTo("Your role may not perform this action.");
    }

    @Test
    void callWithoutLoginStillGets401WithTheBasicChallenge() {
        // Guard: 401 is unchanged; the browser login of the NFR-3 form (HD-129) needs WWW-Authenticate
        assertThat(mvc.post().uri("/api/tickets/1/assign")
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"technicianId": 2, "version": 0}
                        """))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .headers().containsHeader("WWW-Authenticate");
    }

    @Test
    void requesterGets403ForAnotherRequestersTicket() {
        // Given: ticket 1 belongs to another requester (SR-4)
        given(ticketService.getFor(1L, 1L, Role.REQUESTER))
                .willThrow(new TransitionNotPermittedException("A requester can only view own tickets."));

        // When / Then: requester 1 reads it; user id and role come from the login
        assertThat(mvc.get().uri("/api/tickets/1").with(httpBasic("requester", "test-requester")))
                .hasStatus(HttpStatus.FORBIDDEN)
                .bodyJson().extractingPath("$.detail").isEqualTo("A requester can only view own tickets.");
    }

    @Test
    void answerCarriesTheTicketVersion() {
        // Given: ticket 1 is stored in version 1 (AC1, SR-20)
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        ReflectionTestUtils.setField(ticket, "version", 1L);
        given(ticketService.getFor(1L, 3L, Role.MANAGER)).willReturn(ticket);

        // When / Then: the manager reads it and gets the version to send next
        assertThat(mvc.get().uri("/api/tickets/1").with(httpBasic("manager", "test-manager")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.version").isEqualTo(1);
    }

    @Test
    void assignAnswerCarriesTheNewVersion() {
        // Guard (AC2): after the assignment the service returns ticket 1 in version 1
        Ticket ticket = Ticket.create("Projector in B-204 is broken",
                "It does not turn on.", "Hardware", "ext. 2204", 1L, CLOCK);
        ReflectionTestUtils.setField(ticket, "id", 1L);
        ReflectionTestUtils.setField(ticket, "version", 1L);
        given(ticketService.assign(1L, 2L, 3L, 0L)).willReturn(ticket);

        assertThat(mvc.post().uri("/api/tickets/1/assign").with(httpBasic("manager", "test-manager"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"technicianId": 2, "version": 0}
                        """))
                .hasStatusOk()
                .bodyJson().extractingPath("$.version").isEqualTo(1);
    }

    @Test
    void newTicketAnswerCarriesVersion0() {
        // Guard (AC3): a new ticket starts in version 0
        given(ticketService.create(any(Ticket.class))).willAnswer(call -> {
            Ticket stored = call.getArgument(0);
            ReflectionTestUtils.setField(stored, "id", 42L);
            return stored;
        });

        assertThat(mvc.post().uri("/api/tickets").with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson().extractingPath("$.version").isEqualTo(0);
    }
}

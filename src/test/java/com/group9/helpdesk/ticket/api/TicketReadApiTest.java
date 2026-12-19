package com.group9.helpdesk.ticket.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.config.SecurityConfig;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.service.TicketNotFoundException;
import com.group9.helpdesk.ticket.service.TicketService;
import java.time.Clock;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** GET /api/tickets/{id} and its error mapping, with the service mocked (HD-120). */
@WebMvcTest(TicketController.class)
@Import({SecurityConfig.class, DemoUsersConfig.class, FixedClockTestConfig.class})
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class TicketReadApiTest {

    private static final Clock CLOCK = Clock.fixed(FixedClockTestConfig.NOW, ZoneOffset.UTC);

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
        given(ticketService.get(1L)).willReturn(ticket);

        // When / Then: the requester reads it
        assertThat(mvc.get().uri("/api/tickets/1").with(httpBasic("requester", "test-requester")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.id").isEqualTo(1);
    }

    @Test
    void unknownIdGives404WithProblemDetail() {
        // Given: no ticket 999
        given(ticketService.get(999L)).willThrow(new TicketNotFoundException(999L));

        // When / Then
        assertThat(mvc.get().uri("/api/tickets/999").with(httpBasic("requester", "test-requester")))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson().extractingPath("$.detail").isEqualTo("Ticket 999 not found.");
    }
}

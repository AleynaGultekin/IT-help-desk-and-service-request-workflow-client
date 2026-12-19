package com.group9.helpdesk.ticket.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import com.group9.helpdesk.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(TicketController.class)
@Import({SecurityConfig.class, FixedClockTestConfig.class, StubTicketServiceConfig.class})
class TicketSecurityTest {

    private static final String VALID_BODY = """
            {"title": "Projector broken", "description": "Projector in B-204 does not turn on",
             "category": "Hardware", "contactInfo": "ayse@example.com"}
            """;

    @Autowired
    MockMvcTester mvc;

    @Test
    void technicianCannotCreateTicket() {
        // Given: a logged-in technician
        // When / Then
        assertThat(mvc.post().uri("/api/tickets")
                .with(user("tech").roles("TECHNICIAN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void managerCannotCreateTicket() {
        assertThat(mvc.post().uri("/api/tickets")
                .with(user("manager").roles("MANAGER"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void requesterCanCreateTicket() {
        assertThat(mvc.post().uri("/api/tickets")
                .with(user("ayse").roles("REQUESTER"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.CREATED);
    }

    @Test
    void createTicketWithoutLoginIsUnauthorized() {
        assertThat(mvc.post().uri("/api/tickets")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }
}

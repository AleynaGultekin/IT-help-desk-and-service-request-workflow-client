package com.group9.helpdesk.ticket.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(TicketController.class)
@Import({SecurityConfig.class, DemoUsersConfig.class, FixedClockTestConfig.class, StubTicketServiceConfig.class})
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class DemoUsersTest {

    private static final String VALID_BODY = """
            {"title": "Projector broken", "description": "Projector in B-204 does not turn on",
             "category": "Hardware", "contactInfo": "ayse@example.com"}
            """;

    @Autowired
    MockMvcTester mvc;

    @Test
    void requesterLogsInWithHttpBasicAndCreatesTicket() {
        assertThat(mvc.post().uri("/api/tickets")
                .with(httpBasic("requester", "test-requester"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.CREATED);
    }

    @Test
    void requesterWithoutCsrfTokenCreatesTicket() {
        // Given: a real REST client – HTTP Basic, no CSRF token (Esra's finding on HD-93)
        // When / Then
        assertThat(mvc.post().uri("/api/tickets")
                .with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.CREATED);
    }

    @Test
    void wrongPasswordIsUnauthorized() {
        // Given: the demo requester with a wrong password
        // When / Then
        assertThat(mvc.post().uri("/api/tickets")
                .with(httpBasic("requester", "wrong-password"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void ticketCreatedByTheRequesterHasTheRequestersId() {
        // Given: the demo requester (id 1) logged in with HTTP Basic
        // When / Then
        assertThat(mvc.post().uri("/api/tickets")
                .with(httpBasic("requester", "test-requester"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson().extractingPath("$.requesterId").isEqualTo(1);
    }

    @Test
    void secondTechnicianLogsInWhenHisPasswordIsSet() {
        // Given: technician2's password is set in the test properties (HD-145)
        // When / Then: he is authenticated - 403 because only a requester creates tickets, not 401
        assertThat(mvc.post().uri("/api/tickets")
                .with(httpBasic("technician2", "test-technician2"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void secondRequesterLogsInWhenHerPasswordIsSet() {
        // Given: requester2's password is set in the test properties (HD-145)
        // When / Then: she is authenticated as a requester and creates a ticket
        assertThat(mvc.post().uri("/api/tickets")
                .with(httpBasic("requester2", "test-requester2"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .hasStatus(HttpStatus.CREATED);
    }
}

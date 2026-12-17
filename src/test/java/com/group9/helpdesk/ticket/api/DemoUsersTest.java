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
@Import({SecurityConfig.class, DemoUsersConfig.class, FixedClockTestConfig.class})
@TestPropertySource(properties = {
        "helpdesk.demo-users.requester-password=test-requester",
        "helpdesk.demo-users.technician-password=test-technician",
        "helpdesk.demo-users.manager-password=test-manager"
})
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
}

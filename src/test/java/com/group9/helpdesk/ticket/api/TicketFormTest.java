package com.group9.helpdesk.ticket.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import com.group9.helpdesk.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(TicketController.class)
@Import({SecurityConfig.class, FixedClockTestConfig.class, StubTicketServiceConfig.class})
class TicketFormTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void loggedInRequesterSeesTicketFormWithAllFields() {
        // Given: a logged-in requester (NFR-3 task: "create a ticket")
        // When: the requester opens the form page
        // Then: the page has the form and the four fields of POST /api/tickets
        assertThat(mvc.get().uri("/index.html")
                .with(user("ayse").roles("REQUESTER")))
                .hasStatusOk()
                .bodyText()
                .contains("id=\"ticket-form\"",
                        "name=\"title\"", "name=\"description\"",
                        "name=\"category\"", "name=\"contactInfo\"");
    }

    @Test
    void formPageAndTicketApiRequireLogin() {
        // Guard test: the page is not public, and the API stays protected
        assertThat(mvc.get().uri("/")).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(mvc.get().uri("/api/tickets/1")).hasStatus(HttpStatus.UNAUTHORIZED);
    }
}

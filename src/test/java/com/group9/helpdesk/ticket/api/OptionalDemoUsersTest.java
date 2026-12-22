package com.group9.helpdesk.ticket.api;

import static org.assertj.core.api.Assertions.assertThat;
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

/** Guard (HD-145): without their passwords - as in the running app - the optional users do not exist. */
@WebMvcTest(TicketController.class)
@Import({SecurityConfig.class, DemoUsersConfig.class, FixedClockTestConfig.class, StubTicketServiceConfig.class})
@TestPropertySource(locations = "classpath:demo-users-test.properties",
        properties = {"helpdesk.demo-users.technician2-password=", "helpdesk.demo-users.requester2-password="})
class OptionalDemoUsersTest {

    private static final String VALID_BODY = """
            {"title": "Projector broken", "description": "Projector in B-204 does not turn on",
             "category": "Hardware", "contactInfo": "ayse@example.com"}
            """;

    @Autowired
    MockMvcTester mvc;

    @Test
    void optionalUsersWithoutAPasswordCannotLogIn() {
        assertThat(mvc.post().uri("/api/tickets").with(httpBasic("technician2", "test-technician2"))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(mvc.post().uri("/api/tickets").with(httpBasic("requester2", "test-requester2"))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }
}

package com.group9.helpdesk.ticket.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.config.SecurityConfig;
import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.service.Dashboard;
import com.group9.helpdesk.ticket.service.DashboardService;
import com.group9.helpdesk.ticket.service.DashboardTicket;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Dashboard API with the service mocked and the real demo users (HD-132). */
@WebMvcTest(DashboardController.class)
@Import({SecurityConfig.class, DemoUsersConfig.class})
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class DashboardApiTest {

    private static final DashboardTicket PRINTER = new DashboardTicket(
            1L, "Printer is offline", Status.NEW, Priority.MEDIUM, Instant.parse("2026-12-12T10:00:00Z"));

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    DashboardService dashboardService;

    @Test
    void managerGetsHisDashboardLists() {
        // Given: the service has ticket 1 in the manager's open list (AC1)
        given(dashboardService.forUser(3L, Role.MANAGER))
                .willReturn(new Dashboard(List.of(PRINTER), List.of(), List.of()));

        // When / Then: the manager calls the endpoint
        assertThat(mvc.get().uri("/api/dashboard").with(httpBasic("manager", "test-manager")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.open[0].id").isEqualTo(1);
    }
}

package com.group9.helpdesk.ticket.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.config.SecurityConfig;
import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.service.Dashboard;
import com.group9.helpdesk.ticket.service.DashboardService;
import com.group9.helpdesk.ticket.service.DashboardTicket;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Dashboard API with the service mocked and the real demo users (HD-132). */
@WebMvcTest(DashboardController.class)
@Import({SecurityConfig.class, DemoUsersConfig.class})
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class DashboardApiTest {

    private static final DashboardTicket PRINTER = new DashboardTicket(
            1L, "Printer is offline", Status.NEW, Priority.MEDIUM, Instant.parse("2026-12-12T10:00:00Z"), null, null);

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
    @Test
    void technicianGetsTheDashboardForHisOwnIdAndRole() {
        // Given: the service has ticket 2 for technician 2 (AC2, SR-12)
        DashboardTicket projector = new DashboardTicket(
                2L, "Projector in B-204 is broken", Status.ASSIGNED, Priority.HIGH, Instant.parse("2026-12-10T10:00:00Z"), null, null);
        given(dashboardService.forUser(2L, Role.TECHNICIAN))
                .willReturn(new Dashboard(List.of(projector), List.of(), List.of()));

        // When / Then: the technician calls the endpoint
        assertThat(mvc.get().uri("/api/dashboard").with(httpBasic("technician", "test-technician")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.open[0].id").isEqualTo(2);
    }
    @Test
    void requesterGets403WithAProblemDetail() {
        // Given: the service rejects a requester (AC3, D1)
        given(dashboardService.forUser(1L, Role.REQUESTER))
                .willThrow(new TransitionNotPermittedException("Only managers and technicians can access the dashboard"));

        // When / Then
        assertThat(mvc.get().uri("/api/dashboard").with(httpBasic("requester", "test-requester")))
                .hasStatus(HttpStatus.FORBIDDEN)
                .bodyJson().extractingPath("$.detail").isEqualTo("Only managers and technicians can access the dashboard");
    }

    @Test
    void callWithoutLoginGets401() {
        // When / Then: nobody is logged in (AC4)
        assertThat(mvc.get().uri("/api/dashboard"))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void resolutionDeadlineIsShownAsAnIsoTime() {
        // Given: ticket 1 with the Medium resolution deadline (AC5)
        given(dashboardService.forUser(3L, Role.MANAGER))
                .willReturn(new Dashboard(List.of(PRINTER), List.of(), List.of()));

        // When / Then
        assertThat(mvc.get().uri("/api/dashboard").with(httpBasic("manager", "test-manager")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.open[0].resolutionDeadline").isEqualTo("2026-12-12T10:00:00Z");
    }
    @Test
    void escalatedItemShowsTheEscalationReasonAndTimeInTheJson() {
        // Guard (HD-152, AC5): the record's new fields reach the JSON of GET /api/dashboard
        DashboardTicket escalated = new DashboardTicket(
                5L, "Server room is too hot", Status.NEW, Priority.HIGH, Instant.parse("2026-12-10T10:00:00Z"),
                "FIRST_RESPONSE", Instant.parse("2026-12-09T14:00:01Z"));
        given(dashboardService.forUser(3L, Role.MANAGER))
                .willReturn(new Dashboard(List.of(escalated), List.of(escalated), List.of(escalated)));

        assertThat(mvc.get().uri("/api/dashboard").with(httpBasic("manager", "test-manager")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.escalated[0].escalationReason").isEqualTo("FIRST_RESPONSE");
        assertThat(mvc.get().uri("/api/dashboard").with(httpBasic("manager", "test-manager")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.escalated[0].escalatedAt").isEqualTo("2026-12-09T14:00:01Z");
    }
}

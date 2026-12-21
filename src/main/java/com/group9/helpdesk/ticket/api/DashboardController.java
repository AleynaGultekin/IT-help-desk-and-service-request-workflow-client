package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.ticket.service.Dashboard;
import com.group9.helpdesk.ticket.service.DashboardService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/dashboard for the logged-in manager or technician (HD-132, D18, SR-12, SR-23). */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public Dashboard get(Authentication authentication) {
        return new Dashboard(List.of(), List.of(), List.of());
    }
}

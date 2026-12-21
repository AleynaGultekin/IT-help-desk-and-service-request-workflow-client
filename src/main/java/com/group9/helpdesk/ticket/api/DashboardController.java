package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.service.Dashboard;
import com.group9.helpdesk.ticket.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/dashboard for the logged-in manager or technician (HD-132, D18, SR-12, SR-23). */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private static final String ROLE_PREFIX = "ROLE_";

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public Dashboard get(Authentication authentication) {
        Long userId = DemoUsersConfig.DEMO_USER_IDS.get(authentication.getName());
        return dashboardService.forUser(userId, roleOf(authentication));
    }

    private static Role roleOf(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith(ROLE_PREFIX))
                .map(authority -> Role.valueOf(authority.substring(ROLE_PREFIX.length())))
                .findFirst()
                .orElse(null);
    }
}


package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.ticket.domain.Ticket;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.Clock;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final Clock clock;

    public TicketController(Clock clock) {
        this.clock = clock;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request,
                                                 Principal principal) {
        Ticket ticket = Ticket.create(
                request.title(),
                request.description(),
                request.category(),
                request.contactInfo(),
                requesterIdOf(principal),
                clock
        );

        TicketResponse response = new TicketResponse(
                ticket.getTitle(),
                ticket.getStatus(),
                ticket.getCreatedAt(),
                ticket.getRequesterId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** Id of the logged-in demo user; null if the user is not in the demo table (HD-101). */
    private static Long requesterIdOf(Principal principal) {
        return principal == null ? null : DemoUsersConfig.DEMO_USER_IDS.get(principal.getName());
    }
}

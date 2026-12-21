
package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.service.TicketService;
import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import java.time.Clock;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final Clock clock;
    private final TicketService ticketService;

    public TicketController(Clock clock, TicketService ticketService) {
        this.clock = clock;
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request,
                                                 Principal principal) {
        Ticket ticket = ticketService.create(Ticket.create(
                request.title(),
                request.description(),
                request.category(),
                request.contactInfo(),
                userIdOf(principal),
                clock
        ));

        return ResponseEntity.created(URI.create("/api/tickets/" + ticket.getId()))
                .body(TicketResponse.from(ticket));
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable Long id) {
        return TicketResponse.from(ticketService.get(id));
    }

    @PostMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        return TicketResponse.from(ticketService.assign(id, request.technicianId(), request.version()));
    }

    @PostMapping("/{id}/start")
    public TicketResponse start(@PathVariable Long id, @Valid @RequestBody StartRequest request,
                                Principal principal) {
        return TicketResponse.from(ticketService.start(id, userIdOf(principal), request.version()));
    }

    @PostMapping("/{id}/resolve")
    public TicketResponse resolve(@PathVariable Long id, @Valid @RequestBody ResolveRequest request,
                                  Principal principal) {
        return TicketResponse.from(ticketService.resolve(id, userIdOf(principal),
                request.note(), request.resolutionCategory(), request.version()));
    }

    /** Id of the logged-in demo user; null if the user is not in the demo table (HD-101). */
    private static Long userIdOf(Principal principal) {
        return principal == null ? null : DemoUsersConfig.DEMO_USER_IDS.get(principal.getName());
    }
}

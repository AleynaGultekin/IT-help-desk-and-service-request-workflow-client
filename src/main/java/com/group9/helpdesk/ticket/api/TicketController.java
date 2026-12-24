
package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.config.DemoUsersConfig;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.service.TicketService;
import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import java.time.Clock;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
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
    public TicketResponse get(@PathVariable Long id, Authentication authentication) {
        return TicketResponse.from(ticketService.getFor(id, userIdOf(authentication), roleOf(authentication)));
    }

    @PostMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request,
                                 Principal principal) {
        return TicketResponse.from(ticketService.assign(id, request.technicianId(), userIdOf(principal),
                request.version()));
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

    @PostMapping("/{id}/reopen")
    public TicketResponse reopen(@PathVariable Long id, @Valid @RequestBody ReopenRequest request,
                                 Authentication authentication) {
        return TicketResponse.from(ticketService.reopen(id, userIdOf(authentication), roleOf(authentication),
                request.reason(), request.version()));
    }

    @PostMapping("/{id}/priority")
    public TicketResponse changePriority(@PathVariable Long id, @Valid @RequestBody PriorityRequest request,
                                         Authentication authentication) {
        return TicketResponse.from(ticketService.changePriority(id, request.priority(),
                userIdOf(authentication), roleOf(authentication), request.version()));
    }

    @PostMapping("/{id}/hold")
    public TicketResponse hold(@PathVariable Long id, @Valid @RequestBody HoldRequest request,
                               Principal principal) {
        return TicketResponse.from(ticketService.hold(id, userIdOf(principal), request.reason(), request.version()));
    }

    @PostMapping("/{id}/resume")
    public TicketResponse resume(@PathVariable Long id, @Valid @RequestBody ResumeRequest request,
                                 Principal principal) {
        return TicketResponse.from(ticketService.resume(id, userIdOf(principal), request.version()));
    }

    /** Id of the logged-in demo user; null if the user is not in the demo table (HD-101). */
    private static Long userIdOf(Principal principal) {
        return principal == null ? null : DemoUsersConfig.DEMO_USER_IDS.get(principal.getName());
    }

    /** Role of the logged-in user, from its ROLE_ authority (HD-121). */
    private static Role roleOf(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> Role.valueOf(authority.substring("ROLE_".length())))
                .findFirst()
                .orElseThrow(() -> new TransitionNotPermittedException("The login has no role."));
    }
}

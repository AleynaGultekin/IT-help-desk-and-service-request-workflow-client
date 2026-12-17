
package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.ticket.domain.Ticket;
import jakarta.validation.Valid;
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
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request) {
        Ticket ticket = Ticket.create(
                request.title(),
                request.description(),
                request.category(),
                request.contactInfo(),
                null,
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
}

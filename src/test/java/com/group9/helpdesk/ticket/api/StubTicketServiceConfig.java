package com.group9.helpdesk.ticket.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.service.TicketService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** For @WebMvcTest: a TicketService that returns the ticket it gets, without a database (HD-120). */
@TestConfiguration
class StubTicketServiceConfig {

    @Bean
    TicketService ticketService() {
        TicketService service = mock(TicketService.class);
        when(service.create(any(Ticket.class))).thenAnswer(call -> call.getArgument(0));
        return service;
    }
}

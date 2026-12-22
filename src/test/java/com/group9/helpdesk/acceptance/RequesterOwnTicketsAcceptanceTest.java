package com.group9.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** SR-3 / SR-4 over real HTTP (HD-142, HD-145): a requester reads only own tickets. */
class RequesterOwnTicketsAcceptanceTest extends AcceptanceTestBase {

    @Test
    void requesterReadsOwnTicketButAnotherRequesterGets403() {
        // Given: Ayse (requester) creates a ticket
        at("2026-12-14T10:00:00Z");
        long id = ((Number) json(post(REQUESTER, "/api/tickets", """
                {"title": "Projector in B-204 does not turn on", "description": "It does not turn on.",
                 "category": "Hardware", "contactInfo": "ext. 2204"}
                """), "$.id")).longValue();

        // When / Then: Ayse reads her own ticket (SR-3)
        assertThat(get(REQUESTER, "/api/tickets/" + id).getStatusCode()).isEqualTo(HttpStatus.OK);

        // When / Then: another requester gets 403 with a ProblemDetail (SR-4)
        ResponseEntity<String> other = get(REQUESTER2, "/api/tickets/" + id);
        assertThat(other.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat((String) json(other, "$.detail")).isEqualTo("A requester can only view own tickets.");

        // And: technicians and managers still read every ticket by id - intended (reply on #109, SR-4 / SR-12),
        // to be confirmed on 24 Dec; if the team decides otherwise, the technician2 assertion changes
        assertThat(get(TECHNICIAN2, "/api/tickets/" + id).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(get(MANAGER, "/api/tickets/" + id).getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}

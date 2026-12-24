package com.group9.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.ticket.domain.Ticket;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** SR-7 over HTTP: only users with the Technician role can be assigned (DEF-7, HD-163). */
class AssignOnlyTechniciansAcceptanceTest extends AcceptanceTestBase {

    @Test
    void assigningTheRequesterGets400AndNothingChanges() {
        // Given: a new ticket from the requester
        long id = newTicket();
        Ticket before = repository.findById(id).orElseThrow();
        int historyBefore = before.getHistory().size();

        // When: the manager assigns it to the requester (id 1)
        ResponseEntity<String> answer = post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 1, \"version\": " + versionOf(id) + "}");

        // Then: 400 with a ProblemDetail, and the ticket is unchanged (AC1)
        assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(answer.getHeaders().getContentType()).isNotNull();
        assertThat(answer.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();
        assertThat(((Number) json(answer, "$.status")).intValue()).isEqualTo(400);
        Ticket after = repository.findById(id).orElseThrow();
        assertThat(after.getStatus()).isEqualTo(before.getStatus());
        assertThat(after.getAssigneeId()).isNull();
        assertThat(after.getVersion()).isEqualTo(before.getVersion());
        assertThat(after.getHistory()).hasSize(historyBefore);
    }

    @Test
    void assigningTechnician2Works() {
        // Given: a new ticket; technician2 (id 4) exists in the test users (HD-145)
        long id = newTicket();

        // When: the manager assigns it to technician2
        ResponseEntity<String> answer = post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 4, \"version\": " + versionOf(id) + "}");

        // Then: the assignment is accepted (AC4)
        assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((String) json(answer, "$.status")).isEqualTo("ASSIGNED");
        assertThat(repository.findById(id).orElseThrow().getAssigneeId()).isEqualTo(4L);
    }

    private long newTicket() {
        at("2026-12-21T09:00:00Z");
        ResponseEntity<String> created = post(REQUESTER, "/api/tickets", """
                {"title": "Projector in B-204 does not turn on", "description": "It does not turn on.",
                 "category": "Hardware", "contactInfo": "ext. 2204"}
                """);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return ((Number) json(created, "$.id")).longValue();
    }
}

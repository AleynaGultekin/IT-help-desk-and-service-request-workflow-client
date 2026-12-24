package com.group9.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.ticket.domain.TicketHistoryEntry;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** DEF-9 rest (HD-167, D32 amended): the reassignment from On Hold records the logged-in manager. */
class OnHoldReassignmentHistoryAcceptanceTest extends AcceptanceTestBase {

    @Test
    void reassignmentFromOnHoldOverHttpRecordsTheManager() {
        // Given: a ticket assigned to technician 2, started and put On Hold
        at("2026-12-21T09:00:00Z");
        ResponseEntity<String> created = post(REQUESTER, "/api/tickets", """
                {"title": "Projector in B-204 does not turn on", "description": "It does not turn on.",
                 "category": "Hardware", "contactInfo": "ext. 2204"}
                """);
        long id = ((Number) json(created, "$.id")).longValue();
        assertThat(post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 2, \"version\": " + versionOf(id) + "}").getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(post(TECHNICIAN, "/api/tickets/" + id + "/start",
                "{\"version\": " + versionOf(id) + "}").getStatusCode()).isEqualTo(HttpStatus.OK);
        at("2026-12-21T10:00:00Z");
        assertThat(post(TECHNICIAN, "/api/tickets/" + id + "/hold",
                "{\"reason\": \"Waiting for a spare part\", \"version\": " + versionOf(id) + "}").getStatusCode())
                .isEqualTo(HttpStatus.OK);

        // When: the manager reassigns it to technician2 (id 4) at 12:00
        at("2026-12-21T12:00:00Z");
        ResponseEntity<String> reassigned = post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 4, \"version\": " + versionOf(id) + "}");

        // Then: the ON_HOLD -> ASSIGNED entry in the database names the manager (id 3)
        assertThat(reassigned.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<TicketHistoryEntry> history = repository.findById(id).orElseThrow().getHistory();
        assertThat(history).last().satisfies(entry -> {
            assertThat(entry.oldValue()).isEqualTo("ON_HOLD");
            assertThat(entry.newValue()).isEqualTo("ASSIGNED");
            assertThat(entry.changedBy()).isEqualTo(3L);
        });
    }
}

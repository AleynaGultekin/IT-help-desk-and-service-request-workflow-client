package com.group9.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.ticket.scheduling.AutoCloseJob;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** Acceptance scenario 1 – normal flow (docs/specifications.md §4); real HTTP, times in UTC, Mon 14 Dec 2026. */
class Scenario1AcceptanceTest extends AcceptanceTestBase {

    @Autowired
    AutoCloseJob autoCloseJob;

    @Test
    void normalFlowFromCreationToAutoClose() {
        // 1. Mon 10:00 – Ayse (requester) creates the ticket → New (SR-1)
        at("2026-12-14T10:00:00Z");
        ResponseEntity<String> created = post(REQUESTER, "/api/tickets", """
                {"title": "Projector in B-204 does not turn on", "description": "It does not turn on.",
                 "category": "Hardware", "contactInfo": "ext. 2204"}
                """);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat((String) json(created, "$.status")).isEqualTo("NEW");
        long id = ((Number) json(created, "$.id")).longValue();

        // 2. 10:20 – Deniz (manager) sets High → resolution deadline Tue 10:00 (SR-15)
        at("2026-12-14T10:20:00Z");
        assertThat(post(MANAGER, "/api/tickets/" + id + "/priority",
                "{\"priority\": \"HIGH\", \"version\": " + versionOf(id) + "}").getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat((String) json(get(MANAGER, "/api/dashboard"), "$.open[0].resolutionDeadline"))
                .isEqualTo("2026-12-15T10:00:00Z");

        // 3. 11:00 – Deniz assigns Mert (technician 2) → Assigned; first response met (11:00 <= 14:00)
        at("2026-12-14T11:00:00Z");
        ResponseEntity<String> assigned = post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 2, \"version\": " + versionOf(id) + "}");
        assertThat((String) json(assigned, "$.status")).isEqualTo("ASSIGNED");
        assertThat(repository.findById(id).orElseThrow().getFirstRespondedAt())
                .isEqualTo(Instant.parse("2026-12-14T11:00:00Z"));

        // 4. 11:30 – Mert starts work → In Progress
        at("2026-12-14T11:30:00Z");
        assertThat((String) json(post(TECHNICIAN, "/api/tickets/" + id + "/start",
                "{\"version\": " + versionOf(id) + "}"), "$.status")).isEqualTo("IN_PROGRESS");

        // 5. Tue 09:00 – not overdue; Mert resolves before the 10:00 deadline → Resolved
        at("2026-12-15T09:00:00Z");
        assertThat((List<?>) json(get(MANAGER, "/api/dashboard"), "$.overdue")).isEmpty();
        ResponseEntity<String> resolved = post(TECHNICIAN, "/api/tickets/" + id + "/resolve", """
                {"note": "Replaced the lamp; tested with a laptop", "resolutionCategory": "Hardware", "version": %d}
                """.formatted(versionOf(id)));
        assertThat((String) json(resolved, "$.status")).isEqualTo("RESOLVED");

        // 6. Ayse does nothing → still Resolved exactly 7 days later, closed one second after (T10, SR-26)
        at("2026-12-22T09:00:00Z");
        autoCloseJob.closeDueTickets();
        assertThat((String) json(get(REQUESTER, "/api/tickets/" + id), "$.status")).isEqualTo("RESOLVED");
        at("2026-12-22T09:00:01Z");
        autoCloseJob.closeDueTickets();
        assertThat((String) json(get(REQUESTER, "/api/tickets/" + id), "$.status")).isEqualTo("CLOSED");
    }

    @Test
    void anotherTechnicianCannotResolveAndTheTicketStaysInProgress() {
        // Given: Ayse's ticket, assigned to Mert (technician 2) and in progress
        long id = ticketInProgressWithTechnician2();

        // When: another technician (technician2) tries to resolve it (SR-19, "what can go wrong")
        at("2026-12-15T09:00:00Z");
        ResponseEntity<String> response = post(TECHNICIAN2, "/api/tickets/" + id + "/resolve", """
                {"note": "Replaced the lamp; tested with a laptop", "resolutionCategory": "Hardware", "version": %d}
                """.formatted(versionOf(id)));

        // Then: 403 and the ticket is still in progress
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat((String) json(get(REQUESTER, "/api/tickets/" + id), "$.status")).isEqualTo("IN_PROGRESS");
    }

    @Test
    void noteOfTwelveCharactersIsRejectedAndTheTicketStaysInProgress() {
        // Given: Ayse's ticket, assigned to Mert (technician 2) and in progress
        long id = ticketInProgressWithTechnician2();

        // When: Mert resolves with a 12-character note (SR-16, "what can go wrong")
        at("2026-12-15T09:00:00Z");
        ResponseEntity<String> response = post(TECHNICIAN, "/api/tickets/" + id + "/resolve", """
                {"note": "Lamp changed", "resolutionCategory": "Hardware", "version": %d}
                """.formatted(versionOf(id)));

        // Then: 400 and the ticket is still in progress
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat((String) json(get(REQUESTER, "/api/tickets/" + id), "$.status")).isEqualTo("IN_PROGRESS");
    }

    private long ticketInProgressWithTechnician2() {
        at("2026-12-14T10:00:00Z");
        long id = ((Number) json(post(REQUESTER, "/api/tickets", """
                {"title": "Projector in B-204 does not turn on", "description": "It does not turn on.",
                 "category": "Hardware", "contactInfo": "ext. 2204"}
                """), "$.id")).longValue();
        at("2026-12-14T11:00:00Z");
        post(MANAGER, "/api/tickets/" + id + "/assign", "{\"technicianId\": 2, \"version\": " + versionOf(id) + "}");
        at("2026-12-14T11:30:00Z");
        post(TECHNICIAN, "/api/tickets/" + id + "/start", "{\"version\": " + versionOf(id) + "}");
        return id;
    }

    @Test
    void clientUsesOnlyTheVersionsFromTheAnswers() {
        // AC4 (HD-139, SR-20): no versionOf() - every request sends the version from the previous answer
        at("2026-12-14T10:00:00Z");
        ResponseEntity<String> created = post(REQUESTER, "/api/tickets", """
                {"title": "Projector in B-204 does not turn on", "description": "It does not turn on.",
                 "category": "Hardware", "contactInfo": "ext. 2204"}
                """);
        long id = ((Number) json(created, "$.id")).longValue();

        at("2026-12-14T11:00:00Z");
        ResponseEntity<String> assigned = post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 2, \"version\": " + versionIn(created) + "}");
        assertThat(assigned.getStatusCode()).isEqualTo(HttpStatus.OK);

        at("2026-12-14T11:30:00Z");
        ResponseEntity<String> started = post(TECHNICIAN, "/api/tickets/" + id + "/start",
                "{\"version\": " + versionIn(assigned) + "}");
        assertThat(started.getStatusCode()).isEqualTo(HttpStatus.OK);

        at("2026-12-15T09:00:00Z");
        ResponseEntity<String> resolved = post(TECHNICIAN, "/api/tickets/" + id + "/resolve", """
                {"note": "Replaced the lamp; tested with a laptop", "resolutionCategory": "Hardware", "version": %d}
                """.formatted(versionIn(started)));
        assertThat(resolved.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((String) json(resolved, "$.status")).isEqualTo("RESOLVED");
    }

    private static long versionIn(ResponseEntity<String> answer) {
        return ((Number) json(answer, "$.version")).longValue();
    }
}

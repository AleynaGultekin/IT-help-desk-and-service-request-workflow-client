package com.group9.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.scheduling.AutoCloseJob;
import com.group9.helpdesk.ticket.domain.Ticket;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Acceptance scenario 2 – reopen limit exceeded (docs/specifications.md §4); real HTTP, times in UTC, Dec 2026.
 * Ayse = requester (owner), Mert = technician 2, Deniz = manager.
 */
class Scenario2AcceptanceTest extends AcceptanceTestBase {

    @Autowired
    AutoCloseJob autoCloseJob;

    @Test
    void thirdReopenIsRejectedAndTheTicketStaysResolved() {
        // Initial state: owned by Ayse, assigned to Mert, resolved on 1 Dec 10:00, reopen count 0
        long id = ticketResolvedOn1Dec();

        // 1. 2 Dec – Ayse reopens with a reason → Assigned, count 1 (SR-8, SR-13)
        at("2026-12-02T09:00:00Z");
        ResponseEntity<String> first = reopen(REQUESTER, id, "Wi-Fi drops again");
        assertThat(first.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((String) json(first, "$.status")).isEqualTo("ASSIGNED");
        assertThat(stored(id).getReopenCount()).isEqualTo(1);

        // 2. 3 Dec 10:00 – Mert resolves again
        resolveAgain(id, "2026-12-03T09:00:00Z", "2026-12-03T10:00:00Z");

        // 3. 4 Dec – Deniz (manager) reopens with a reason → Assigned, count 2 (a manager's reopen counts, SR-9)
        at("2026-12-04T09:00:00Z");
        ResponseEntity<String> second = reopen(MANAGER, id, "Ayse called again, the access point restarts");
        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(stored(id).getReopenCount()).isEqualTo(2);

        // 4. 5 Dec 10:00 – Mert resolves again
        resolveAgain(id, "2026-12-05T09:00:00Z", "2026-12-05T10:00:00Z");

        // 5. 6 Dec – Ayse tries a third reopen → 409, status stays Resolved, count stays 2 (SR-9)
        at("2026-12-06T09:00:00Z");
        ResponseEntity<String> third = reopen(REQUESTER, id, "Still dropping");
        assertThat(third.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        // the 409 comes from the limit (SR-9), not from the window (SR-10): the limit is checked first
        assertThat((String) json(third, "$.detail")).contains("already been reopened");
        Ticket after = stored(id);
        assertThat(after.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(after.getReopenCount()).isEqualTo(2);

        // Final state: still Resolved exactly 7 days after the last resolution, closed one second later (T10, SR-26)
        at("2026-12-12T10:00:00Z");
        autoCloseJob.closeDueTickets();
        assertThat(stored(id).getStatus()).isEqualTo(Status.RESOLVED);
        at("2026-12-12T10:00:01Z");
        autoCloseJob.closeDueTickets();
        assertThat(stored(id).getStatus()).isEqualTo(Status.CLOSED);
    }

    @Test
    void reopenOnTheLastSecondOfTheWindowIsAllowed() {
        // After step 2: count 1, resolved again on 3 Dec 10:00 → window ends 10 Dec 10:00:00 (SR-10, A7)
        long id = ticketReopenedOnceAndResolvedOn3Dec();

        at("2026-12-10T10:00:00Z");
        ResponseEntity<String> response = reopen(REQUESTER, id, "Wi-Fi drops again");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(stored(id).getReopenCount()).isEqualTo(2);
    }

    @Test
    void reopenOneSecondAfterTheWindowIsRejected() {
        long id = ticketReopenedOnceAndResolvedOn3Dec();

        at("2026-12-10T10:00:01Z");
        ResponseEntity<String> response = reopen(REQUESTER, id, "Wi-Fi drops again");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        Ticket after = stored(id);
        assertThat(after.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(after.getReopenCount()).isEqualTo(1);
    }

    @Test
    void reopenWithoutAReasonIsRejected() {
        long id = ticketResolvedOn1Dec();

        at("2026-12-02T09:00:00Z");
        ResponseEntity<String> response = reopen(REQUESTER, id, "   ");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Ticket after = stored(id);
        assertThat(after.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(after.getReopenCount()).isZero();
    }

    /** Ayse creates on 30 Nov, Deniz assigns Mert, Mert starts and resolves on 1 Dec 10:00. */
    private long ticketResolvedOn1Dec() {
        at("2026-11-30T09:00:00Z");
        ResponseEntity<String> created = post(REQUESTER, "/api/tickets", """
                {"title": "Wi-Fi in the library drops", "description": "The connection drops every few minutes.",
                 "category": "Network", "contactInfo": "ext. 2210"}
                """);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long id = ((Number) json(created, "$.id")).longValue();

        at("2026-11-30T09:30:00Z");
        assertThat(post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 2, \"version\": " + versionOf(id) + "}").getStatusCode())
                .isEqualTo(HttpStatus.OK);
        resolveAgain(id, "2026-11-30T10:00:00Z", "2026-12-01T10:00:00Z");
        return id;
    }

    private long ticketReopenedOnceAndResolvedOn3Dec() {
        long id = ticketResolvedOn1Dec();
        at("2026-12-02T09:00:00Z");
        assertThat(reopen(REQUESTER, id, "Wi-Fi drops again").getStatusCode()).isEqualTo(HttpStatus.OK);
        resolveAgain(id, "2026-12-03T09:00:00Z", "2026-12-03T10:00:00Z");
        return id;
    }

    /** Mert starts work and resolves (a reopened ticket is Assigned, so it has to be started first). */
    private void resolveAgain(long id, String startAt, String resolveAt) {
        at(startAt);
        assertThat(post(TECHNICIAN, "/api/tickets/" + id + "/start",
                "{\"version\": " + versionOf(id) + "}").getStatusCode()).isEqualTo(HttpStatus.OK);
        at(resolveAt);
        ResponseEntity<String> resolved = post(TECHNICIAN, "/api/tickets/" + id + "/resolve", """
                {"note": "Restarted the access point and updated its firmware", "resolutionCategory": "Network", "version": %d}
                """.formatted(versionOf(id)));
        assertThat((String) json(resolved, "$.status")).isEqualTo("RESOLVED");
    }

    private ResponseEntity<String> reopen(String user, long id, String reason) {
        String escaped = reason.replace("\\", "\\\\").replace("\"", "\\\"");
        return post(user, "/api/tickets/" + id + "/reopen",
                "{\"reason\": \"" + escaped + "\", \"version\": " + versionOf(id) + "}");
    }

    private Ticket stored(long id) {
        return repository.findById(id).orElseThrow();
    }
}

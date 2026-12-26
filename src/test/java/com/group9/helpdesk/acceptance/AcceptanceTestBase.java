package com.group9.helpdesk.acceptance;

import com.group9.helpdesk.TestcontainersConfiguration;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.RestClient;

/** Real HTTP against the running app, PostgreSQL in Testcontainers, demo users and a movable clock. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({TestcontainersConfiguration.class, AcceptanceTestConfig.class})
@TestPropertySource(locations = "classpath:demo-users-test.properties")
abstract class AcceptanceTestBase {

    protected static final String REQUESTER = "requester";
    protected static final String TECHNICIAN = "technician";
    protected static final String MANAGER = "manager";
    protected static final String TECHNICIAN2 = "technician2";
    protected static final String REQUESTER2 = "requester2";

    @Value("${local.server.port}")
    int port;

    @Autowired
    protected MutableClock clock;

    @Autowired
    protected TicketRepository repository;

    private RestClient http;

    @BeforeEach
    void setUpHttp() {
        http = RestClient.builder().baseUrl("http://localhost:" + port).build();
    }

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    protected void at(String isoInstant) {
        clock.setTo(Instant.parse(isoInstant));
    }

    protected ResponseEntity<String> post(String user, String path, String json) {
        return http.post().uri(path)
                .headers(headers -> headers.setBasicAuth(user, "test-" + user))
                .contentType(MediaType.APPLICATION_JSON)
                .body(json)
                .retrieve()
                .onStatus(status -> true, (request, response) -> { })
                .toEntity(String.class);
    }

    protected ResponseEntity<String> get(String user, String path) {
        return http.get().uri(path)
                .headers(headers -> headers.setBasicAuth(user, "test-" + user))
                .retrieve()
                .onStatus(status -> true, (request, response) -> { })
                .toEntity(String.class);
    }

    protected static <T> T json(ResponseEntity<String> response, String path) {
        return JsonPath.read(response.getBody(), path);
    }

    /** Version the client has to send (read from the database; since HD-139 the answers carry it too). */
    protected long versionOf(long ticketId) {
        return repository.findById(ticketId).orElseThrow().getVersion();
    }
}

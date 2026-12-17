package com.group9.helpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:demo-users-test.properties")
@AutoConfigureMockMvc
class HealthEndpointTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void healthEndpointIsReachableWithoutLogin() {
        // Given: a request without any login
        // When / Then
        assertThat(mvc.get().uri("/actuator/health"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.status").isEqualTo("UP");
    }

    @Test
    void infoEndpointNeedsLogin() {
        // Given: a request without any login
        // When / Then
        assertThat(mvc.get().uri("/actuator/info"))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }
}

package com.group9.helpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class HelpdeskApplicationTests {

	@Autowired
	Clock clock;

	@Test
	void contextLoadsAndProvidesUtcClock() {
		assertThat(clock).isNotNull();
		assertThat(clock.getZone()).isEqualTo(ZoneOffset.UTC);
	}

}

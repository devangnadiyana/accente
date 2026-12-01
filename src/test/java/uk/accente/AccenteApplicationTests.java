package uk.accente;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

// Starts the whole app with the test settings: offline stand-ins and a throwaway database.
// Every Spring test uses the same settings, so the app is started once and shared.
@SpringBootTest
@TestPropertySource("classpath:accente-test.properties")
class AccenteApplicationTests {

	// An empty test that still proves a lot: if any class can't be built, any data file is
	// broken or any table can't be created, the app fails to start and this test fails.
	@Test
	void contextLoads() {
	}

}

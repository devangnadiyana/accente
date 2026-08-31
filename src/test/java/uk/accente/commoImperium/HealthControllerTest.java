package uk.accente.commoImperium;

import org.junit.jupiter.api.Test;
import uk.accente.commoImperium.api.HealthController;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTest {

    @Test
    void healthSaysOk() {
        // Call the method directly, like any normal Java object. No web server needed.
        Map<String, Object> result = new HealthController().health();

        assertEquals(true, result.get("ok"));
        assertEquals("accente", result.get("app"));
    }
}

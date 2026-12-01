package uk.accente;

import org.junit.jupiter.api.Test;
import uk.accente.api.HealthController;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTest {

    @Test
    void healthSaysOk() {
        // Calls the method directly, like any Java object. No web server needed.
        Map<String, Object> result = new HealthController().health();

        assertEquals(true, result.get("ok"));
        assertEquals("accente", result.get("app"));
    }
}

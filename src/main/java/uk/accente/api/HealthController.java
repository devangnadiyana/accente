package uk.accente.api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Health check. GET /api/health says the app is running, which version it is and the
 * server time.
 */
@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, Object> health(){

        return Map.of(
                "ok", true,
                "app", "accente",
                "version", "0.1.0",
                "time", Instant.now().toString()
        );
    }
}

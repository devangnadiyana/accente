package uk.accente.commoImperium.api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController

public class HealthController {

    @GetMapping("/api/health")
    public Map<String, Object> health(){

        return Map.of(
                "ok", true,
                "app", "accente",
                "version", "0.0.1",
                "time", Instant.now().toString()
        );
    }
}

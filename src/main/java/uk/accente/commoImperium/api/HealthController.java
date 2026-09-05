package uk.accente.commoImperium.api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController

//HealthController is a worker standing at a specific counter called /api/health.
// The line package uk.accente.commoImperium.api; tells Java where that worker lives,
// and because that location is inside commoImperium, Spring’s main app can discover it when it
// scans the building; if you put the class outside that area, Spring never hires the worker,
// so visiting /api/health gives a 404 because nobody is assigned to that counter.
// @RestController tells Spring, “this class handles web requests, and whatever its methods
// return should be sent directly back to the caller as data.” Then @GetMapping("/api/health")
// means, “when somebody sends a GET request to /api/health, run the health() method”;
// GET basically means “give me information, don’t change anything.”
// The method returns a Java Map, which is just pairs like "ok" → true and "app" → "accente",
// and Spring uses Jackson behind the scenes to turn that Java object into JSON like {"ok":true,"app":"accente",...}
// before sending it over the internet.
// This endpoint is basically your app answering the question “Are you alive, which version are you,
// and what time is it?”—so your browser,
// another service, or a monitoring system can call http://localhost:8000/api/health and
// quickly check that the server is actually running and responding.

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

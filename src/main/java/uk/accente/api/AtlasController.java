package uk.accente.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.Persona;
import uk.accente.atlas.AtlasFeature;
import uk.accente.atlas.AtlasLoader;
import uk.accente.persona.PersonaLoader;

import java.util.ArrayList;
import java.util.List;

/**
 * Reference data for the screens: which cities, which characters, which features.
 * Nothing here changes while the app runs, and nothing here costs money to call.
 *
 *   GET /api/cities                 [ "glasgow", "newcastle" ]
 *   GET /api/personas               the characters to choose from
 *   GET /api/atlas?city=glasgow     every feature of that city's accent
 */
@RestController
public class AtlasController {

    private final AtlasLoader atlas;
    private final PersonaLoader character;

    public AtlasController(AtlasLoader atlas, PersonaLoader character) {
        this.atlas = atlas;
        this.character = character;
    }

    @GetMapping("/api/cities")
    public List<String> cities() {
        return atlas.cities();
    }

    /**
     * A character as the screen sees it. The prompt is left out on purpose: it is our
     * instruction to the AI, and it never goes out through the API.
     */
    public record PersonaView(String id, String name, String city, String role, boolean hasAtlas) {
    }

    @GetMapping("/api/personas")
    public List<PersonaView> personas() {
        List<PersonaView> views = new ArrayList<>();
        for (Persona p : character.all()) {
            views.add(new PersonaView(p.personaId(), p.name(), p.city(), p.role(), atlas.knows(p.city())));
        }
        return views;
    }

    @GetMapping("/api/atlas")
    public List<AtlasFeature> atlas(@RequestParam String city) {
        if (!atlas.knows(city)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No Atlas for '" + city + "' yet. Available: " + atlas.cities());
        }
        return atlas.featuresOf(city);
    }
}

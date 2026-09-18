package uk.accente.commoImperium.persona;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.commoImperium.Persona;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// One shared library of characters. @Service = Spring builds ONE at startup and hands it to anyone who asks.
@Service
public class PersonaLoader {

    // id -> Persona. Nothing writes to it after startup, so a plain HashMap would do;
    // ConcurrentHashMap costs nothing and matches your store.
    private final Map<String, Persona> personas = new ConcurrentHashMap<>();

    public PersonaLoader() {
        // The id is TYPED, not generated. "glasgow_morag" is a name we chose,
        // exactly as the URL will send it. No UUID anywhere in this class.
        Persona morag = new Persona(
                "glasgow_morag",
                "Morag",
                "Glasgow",
                "Ward sister on an acute medical ward",
                """
                PASTE MORAG'S PROMPT TEXT HERE, moved out of MoragService.
                """
        );
        // Stored under the same hand-written id, so get("glasgow_morag") finds her.
        personas.put(morag.personaId(), morag);
    }

    // Same shape as your store's find: one lookup, null check, proper 404 naming what was asked for.
    public Persona get(String id) {
        Persona p = personas.get(id);
        if (p == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No persona called '" + id + "'. Available: " + personas.keySet());
        }
        return p;
    }
}

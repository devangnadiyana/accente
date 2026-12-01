package uk.accente.persona;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.Persona;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PersonaLoaderTest {

    private final PersonaLoader characters = new PersonaLoader();

    @Test
    void everyCharacterComesBackSortedById() {
        List<String> ids = new ArrayList<>();
        for (Persona p : characters.all()) {
            ids.add(p.personaId());
        }
        assertEquals(List.of("birmingham_wesley", "edinburgh_struan", "glasgow_morag", "london_terry", "newcastle_johnny"), ids);
    }

    @Test
    void aCharacterIsFoundByIdAndKnowsItsCity() {
        Persona johnny = characters.get("newcastle_johnny");
        assertEquals("Johnny Dogs", johnny.name());
        assertEquals("newcastle", johnny.city());   // the region "Newcastle", in lower case
    }

    @Test
    void theFirstCharacterFromACity() {
        assertEquals("glasgow_morag", characters.firstFrom("glasgow").personaId());
        assertNull(characters.firstFrom("cardiff"));
    }

    @Test
    void anUnknownIdOrNoIdAtAllIsA404() {
        assertThrows(ResponseStatusException.class, () -> characters.get("nobody"));
        assertThrows(ResponseStatusException.class, () -> characters.get(null));
    }
}

package uk.accente;

import java.util.Locale;

/**
 * A character the learner can talk to: who they are, and the prompt that tells the AI how
 * to speak as them.
 */
public record Persona (String personaId, String name, String region, String role, String prompt) {

    /**
     * The region in lower case: "Glasgow" -> "glasgow".
     * That short name is the key for everything city-based: the Atlas file, the clips file,
     * the learner's profile. One spelling everywhere, so nothing fails to match on a capital letter.
     */
    public String city() {
        return region.toLowerCase(Locale.ROOT);
    }
}

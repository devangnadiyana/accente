package uk.accente.atlas;

import java.util.List;

/**
 * One thing about an accent that trips a newcomer up. One line of an Atlas file.
 *
 * id       "gla.nae"                 a short name the rest of the app refers to it by
 * city     "glasgow"
 * layer    one of six: sounds, rhythm, linking, words, grammar, meaning
 * level    1 = met in the first days, 3 = harder or rarer
 * name     "-nae = not: cannae, dinnae, didnae"   what the learner sees
 * cues     [cannae, dinnae, didnae...]            the spellings that reveal it in a written line
 * example  "Ah cannae see it."
 * plain    "I can't see it."                      the same thing in plain English
 * note     a sentence of explanation, may be empty
 * source   where the line was confirmed; empty means nobody has confirmed it yet
 *
 * Some features have no cues, because they are sounds that spelling does not show (a swallowed "t").
 * Those are trained by the recorded clips in the listening check, not spotted in chat text.
 */
public record AtlasFeature(String id, String city, String layer, int level, String name,
                           List<String> cues, String example, String plain, String note, String source) {

    public boolean hasCues() {
        return !cues.isEmpty();
    }
}

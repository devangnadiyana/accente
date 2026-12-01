package uk.accente.text;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordsTest {

    @Test
    void capitalsAndPunctuationDisappear() {
        assertEquals(List.of("sorry", "could", "you", "say", "that", "again"),
                Words.of("Sorry, could you say that AGAIN?"));
    }

    @Test
    void anApostropheInsideAWordStaysAndOneAtTheEdgeGoes() {
        assertEquals(List.of("ah'm", "away", "wi", "ma", "pal"), Words.of("Ah'm away wi' ma pal"));
        assertEquals(List.of("mon", "then"), Words.of("'Mon then!"));
    }

    @Test
    void aCurlyApostropheFromAPhoneIsTheSameAsAPlainOne() {
        assertEquals(Words.of("didn't"), Words.of("didn\u2019t"));   // \u2019 is the curly apostrophe
    }

    @Test
    void aHyphenSplitsAWordInTwo() {
        assertEquals(List.of("why", "aye", "man"), Words.of("Why-aye, man"));
    }

    @Test
    void nothingInGivesAnEmptyList() {
        assertTrue(Words.of(null).isEmpty());
        assertTrue(Words.of("  ?!  ").isEmpty());
    }

    @Test
    void aPhraseIsFoundOnlyAsWholeWordsSideBySide() {
        List<String> sentence = Words.of("Sorry, no pasta for me");
        assertTrue(Words.contains(sentence, List.of("no", "pasta")));
        assertFalse(Words.contains(sentence, List.of("pasta", "no")));   // wrong order
        assertFalse(Words.contains(sentence, List.of("past")));          // part of a word is not a word
        assertFalse(Words.contains(sentence, List.of()));                // an empty phrase is never found
    }
}

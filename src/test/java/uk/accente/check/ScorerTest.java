package uk.accente.check;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScorerTest {

    private final Scorer scorer = new Scorer();

    private static final String SAID = "Ah'm away tae get the messages";
    private static final String PLAIN = "I'm going to get the shopping";

    @Test
    void typingTheExactLineScoresFullMarks() {
        Scorer.Score score = scorer.score("Ah'm away tae get the messages", SAID, PLAIN);
        assertEquals(100, score.score());
        assertEquals("said", score.bestAgainst());
        assertTrue(score.missed().isEmpty());
    }

    @Test
    void capitalsPunctuationAndShortFormsDoNotCostMarks() {
        assertEquals(100, scorer.score("i am going to get the shopping!!", SAID, PLAIN).score());
    }

    @Test
    void understandingInPlainEnglishIsFullUnderstanding() {
        Scorer.Score score = scorer.score("I'm going to get the shopping", SAID, PLAIN);
        assertEquals(100, score.score());
        assertEquals("plain", score.bestAgainst());
    }

    @Test
    void aNearMissGetsMostOfTheMarksAndNamesTheWord() {
        // one word of seven wrong: 1 - 1/7 = 0.857 -> 86
        Scorer.Score score = scorer.score("I'm going to get the shop", SAID, PLAIN);
        assertEquals(86, score.score());
        assertEquals("plain", score.bestAgainst());
        assertTrue(score.missed().contains("shopping"));
    }

    @Test
    void leavingWordsOutLowersTheMarkAndListsThem() {
        // "The wean's been greetin aw night" with the two dialect words not caught
        Scorer.Score score = scorer.score("the been all night", "The wean's been greetin aw night", "The child has been crying all night");
        assertTrue(score.score() < 70, "score was " + score.score());
        assertTrue(score.missed().contains("crying") || score.missed().contains("greetin"));
    }

    @Test
    void smallWordsAreNeverReportedAsMissed() {
        Scorer.Score score = scorer.score("shopping", SAID, PLAIN);
        assertFalse(score.missed().contains("the"));
        assertFalse(score.missed().contains("to"));
    }

    @Test
    void nothingTypedScoresZero() {
        assertEquals(0, scorer.score("", SAID, PLAIN).score());
        assertEquals(0, scorer.score(null, SAID, PLAIN).score());
    }

    @Test
    void ramblingCannotGoBelowZero() {
        assertEquals(0, scorer.score("one two three four five six seven eight nine ten eleven twelve", "Aye", "Yes").score());
    }
}

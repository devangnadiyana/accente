package uk.accente.persona;

import org.junit.jupiter.api.Test;
import uk.accente.Persona;
import uk.accente.atlas.AtlasFeature;
import uk.accente.learner.Difficulty;
import uk.accente.learner.FeatureProgress;
import uk.accente.learner.LearnerProfile;
import uk.accente.llm.ChatModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PersonaService tested with a stand-in AI. ChatModel has one method, so a test can write one
 * on the spot and decide exactly what "the AI" says.
 */
class PersonaServiceTest {

    private static final Persona MORAG = new Persona("glasgow_morag", "Morag", "Glasgow", "Ward sister", "You are Morag.");

    private static FeatureProgress progress(String id, String name, String example) {
        AtlasFeature feature = new AtlasFeature(id, "glasgow", "words", 1, name, List.of("x"), example, "plain", "", "");
        return new FeatureProgress(feature, 1, 0, 0.67, "weak");
    }

    private static LearnerProfile profile(Difficulty difficulty, List<FeatureProgress> weak, List<FeatureProgress> next) {
        return new LearnerProfile("learner-1", "glasgow", difficulty, difficulty.speed(), 47, 2, 0, weak, next, List.of());
    }

    @Test
    void withNoLearnerTheCharacterSheetIsUsedAsItIs() {
        PersonaService service = new PersonaService((system, history, maxTokens) -> "unused");
        assertEquals("You are Morag.", service.briefFor(MORAG, null));
    }

    @Test
    void theBriefNamesTheLearnersWeakSpotsAndWhatComesNext() {
        PersonaService service = new PersonaService((system, history, maxTokens) -> "unused");
        LearnerProfile profile = profile(Difficulty.LOW,
                List.of(progress("gla.messages", "messages = shopping", "Ah'm away tae get the messages.")),
                List.of(progress("gla.wee", "wee = small, a little", "Gie's a wee minute.")));

        String brief = service.briefFor(MORAG, profile);

        assertTrue(brief.startsWith("You are Morag."));
        assertTrue(brief.contains(Difficulty.LOW.brief()));
        assertTrue(brief.contains("messages = shopping"));
        assertTrue(brief.contains("Ah'm away tae get the messages."));
        assertTrue(brief.contains("wee = small, a little"));
        assertTrue(brief.contains("Never mention them"));
    }

    @Test
    void anEmptyProfileStillSetsTheDifficulty() {
        PersonaService service = new PersonaService((system, history, maxTokens) -> "unused");
        String brief = service.briefFor(MORAG, profile(Difficulty.HIGH, List.of(), List.of()));
        assertTrue(brief.contains(Difficulty.HIGH.brief()));
        assertFalse(brief.contains("struggled with these before"));
        assertFalse(brief.contains("new to them"));
    }

    @Test
    void replyPassesTheBriefAndTheHistoryToTheModel() {
        ChatModel echo = (system, history, maxTokens) -> system + " / " + history.size() + " / " + maxTokens;
        assertEquals("the brief / 0 / 300", new PersonaService(echo).reply(List.of(), "the brief"));
    }

    @Test
    void plainEnglishReadsNumberedLinesBackInOrder() {
        ChatModel tidy = (system, history, maxTokens) -> "1. I'm going to get the shopping.\n2) The child is crying.";
        List<String> plain = new PersonaService(tidy).plainEnglish(
                List.of("Ah'm away tae get the messages.", "The wean's greetin'."));
        assertEquals(List.of("I'm going to get the shopping.", "The child is crying."), plain);
    }

    @Test
    void plainEnglishSurvivesAnUntidyAnswer() {
        // chatty text around the list, a line missing, and a number that does not exist
        ChatModel untidy = (system, history, maxTokens) -> "Sure! Here you go:\n2. The child is crying.\n7. Something else.";
        List<String> plain = new PersonaService(untidy).plainEnglish(List.of("line one", "line two"));
        assertEquals(List.of("", "The child is crying."), plain);
    }

    @Test
    void plainEnglishSurvivesTheModelFailing() {
        ChatModel broken = (system, history, maxTokens) -> {
            throw new IllegalStateException("no internet");
        };
        assertEquals(List.of("", ""), new PersonaService(broken).plainEnglish(List.of("a", "b")));
        assertTrue(new PersonaService(broken).plainEnglish(List.of()).isEmpty());
    }
}

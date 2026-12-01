package uk.accente.conversation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.atlas.AtlasFeature;
import uk.accente.atlas.AtlasLoader;
import uk.accente.learner.Difficulty;
import uk.accente.learner.FeatureProgress;
import uk.accente.learner.Learner;
import uk.accente.learner.LearnerProfile;
import uk.accente.learner.ProfileService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whole conversations, start to finish, through the real service and a real (throwaway) database.
 * The character is the offline script (ScriptedChat), so every line it says is known in advance:
 *
 *   Johnny, line 1: "Alreet pet? Where ye gannin the day?"
 *   Johnny, line 2: "Why aye, I'll have ye there in ten minutes, nee bother."
 *
 * Which Atlas features are in line 1 is not written down here. The tests ask the Atlas, so
 * they keep passing when a local speaker rewrites newcastle.txt.
 */
@SpringBootTest
@TestPropertySource("classpath:accente-test.properties")
class ConversationFlowTest {

    private static final String JOHNNY_1 = "Alreet pet? Where ye gannin the day?";
    private static final String JOHNNY_2 = "Why aye, I'll have ye there in ten minutes, nee bother.";

    @Autowired
    ConversationService flow;

    @Autowired
    ProfileService profiles;

    @Autowired
    AtlasLoader atlas;

    /** What the Atlas finds in Johnny's first line. There must be something, or these tests prove nothing. */
    private List<AtlasFeature> inJohnnysFirstLine() {
        List<AtlasFeature> features = atlas.featuresIn("newcastle", JOHNNY_1);
        assertFalse(features.isEmpty(), "the Atlas no longer finds anything in: " + JOHNNY_1);
        return features;
    }

    private static List<String> ids(List<AtlasFeature> features) {
        List<String> ids = new ArrayList<>();
        for (AtlasFeature feature : features) {
            ids.add(feature.id());
        }
        return ids;
    }

    private static List<String> names(List<AtlasFeature> features) {
        List<String> names = new ArrayList<>();
        for (AtlasFeature feature : features) {
            names.add(feature.name());
        }
        return names;
    }

    private static List<String> weakIds(LearnerProfile profile) {
        List<String> ids = new ArrayList<>();
        for (FeatureProgress progress : profile.weak()) {
            ids.add(progress.feature().id());
        }
        return ids;
    }

    @Test
    void aNewChatStartsAndTheCharacterAnswers() {
        Turn first = flow.takeTurn(null, "newcastle_johnny", null, "Hello, Jesmond please");

        assertNotNull(first.conversationId());
        assertEquals("Johnny Dogs", first.speaker());
        assertEquals("Hello, Jesmond please", first.you());
        assertEquals(JOHNNY_1, first.reply());
        assertFalse(first.askedForRepeat());
        assertTrue(first.missedFeatures().isEmpty());
        assertEquals("/api/say?conversation=" + first.conversationId(), first.audioUrl());
    }

    @Test
    void theCharacterCanSpeakFirstAndThenTheFirstSorryAlreadyCounts() {
        Turn opening = flow.open("newcastle_johnny", null);

        assertNotNull(opening.conversationId());
        assertNull(opening.you());                      // the learner has not spoken
        assertEquals(JOHNNY_1, opening.reply());
        assertFalse(opening.askedForRepeat());

        Turn second = flow.takeTurn(opening.conversationId(), null, null, "Sorry?");

        assertTrue(second.askedForRepeat());            // their very first line is already a breakdown
        assertEquals(JOHNNY_2, second.reply());         // and the character has moved on to his second line
        assertEquals(1, flow.breakdownsOf(opening.conversationId()).size());

        // The stage direction that stood in for the learner's first line was never saved.
        ConversationService.Transcript transcript = flow.transcriptOf(opening.conversationId());
        assertEquals(3, transcript.lines().size());     // character, learner, character
        assertEquals("assistant", transcript.lines().get(0).role());
        for (ConversationService.Line line : transcript.lines()) {
            assertFalse(line.text().equals(ConversationService.OPENING_CUE));
        }
    }

    @Test
    void openingWithAnUnknownCharacterOrLearnerIsRefused() {
        assertThrows(ResponseStatusException.class, () -> flow.open("no_such_persona", null));
        assertThrows(ResponseStatusException.class, () -> flow.open(null, "no-such-learner"));
        assertEquals("Morag", flow.open(null, null).speaker());   // nobody named: the default character
    }

    @Test
    void theSecondTurnStaysInTheSameChatAndTheCharacterMovesOn() {
        Turn first = flow.takeTurn(null, "newcastle_johnny", null, "Hello");
        Turn second = flow.takeTurn(first.conversationId(), null, null, "Jesmond, please.");

        assertEquals(first.conversationId(), second.conversationId());
        assertEquals(JOHNNY_2, second.reply());
        assertEquals(4, flow.transcriptOf(first.conversationId()).lines().size());   // learner, character, learner, character
    }

    @Test
    void withNoCharacterNamedYouGetMorag() {
        assertEquals("Morag", flow.takeTurn(null, null, null, "Hello").speaker());
    }

    @Test
    void sorryAfterALineIsABreakdownTaggedByTheAtlas() {
        List<AtlasFeature> expected = inJohnnysFirstLine();
        Turn first = flow.takeTurn(null, "newcastle_johnny", null, "Hello");
        Turn second = flow.takeTurn(first.conversationId(), null, null, "Sorry?");

        assertTrue(second.askedForRepeat());
        assertEquals(names(expected), second.missedFeatures());

        List<ConversationService.Missed> missed = flow.breakdownsOf(first.conversationId());
        assertEquals(1, missed.size());
        assertEquals("Sorry?", missed.get(0).youSaid());
        assertEquals(JOHNNY_1, missed.get(0).line());
        assertEquals(ids(expected), ids(missed.get(0).features()));
    }

    @Test
    void sorryAsTheVeryFirstLineIsNotABreakdown() {
        Turn first = flow.takeTurn(null, "newcastle_johnny", null, "Sorry?");

        assertFalse(first.askedForRepeat());
        assertTrue(flow.breakdownsOf(first.conversationId()).isEmpty());
    }

    @Test
    void anOrdinaryAnswerIsNotABreakdown() {
        Turn first = flow.takeTurn(null, "newcastle_johnny", null, "Hello");
        Turn second = flow.takeTurn(first.conversationId(), null, null, "To Jesmond, please.");

        assertFalse(second.askedForRepeat());
        assertTrue(second.missedFeatures().isEmpty());
        assertTrue(flow.breakdownsOf(first.conversationId()).isEmpty());
    }

    @Test
    void aSignedInLearnersMissesBecomeTheirWeakSpots() {
        List<AtlasFeature> expected = inJohnnysFirstLine();
        Learner learner = profiles.register("Asha", "newcastle", "Hindi");
        Turn first = flow.takeTurn(null, "newcastle_johnny", learner.getId(), "Hello");
        flow.takeTurn(first.conversationId(), null, null, "Sorry?");

        LearnerProfile profile = profiles.profileOf(learner.getId(), "newcastle");

        assertEquals(expected.size(), profile.featuresMet());
        // The profile lists the three worst. Every one of them must be a feature of the missed line.
        assertEquals(Math.min(3, expected.size()), profile.weak().size());
        assertTrue(ids(expected).containsAll(weakIds(profile)), "weak: " + weakIds(profile));
    }

    @Test
    void carryingOnCountsAsHavingFollowedTheLine() {
        List<AtlasFeature> expected = inJohnnysFirstLine();
        Learner learner = profiles.register("Bo", "newcastle", null);
        Turn first = flow.takeTurn(null, "newcastle_johnny", learner.getId(), "Hello");
        flow.takeTurn(first.conversationId(), null, null, "To Jesmond, please.");

        LearnerProfile profile = profiles.profileOf(learner.getId(), "newcastle");
        assertEquals(expected.size(), profile.featuresMet());
        assertTrue(profile.weak().isEmpty());
    }

    @Test
    void fourRepeatsInARowTurnTheDifficultyDown() {
        Learner learner = profiles.register("Chen", "newcastle", null);
        Turn first = flow.takeTurn(null, "newcastle_johnny", learner.getId(), "Hello");
        assertEquals(Difficulty.MEDIUM, profiles.find(learner.getId()).getDifficulty());

        for (int i = 0; i < 4; i++) {
            flow.takeTurn(first.conversationId(), null, null, "Sorry?");
        }
        assertEquals(Difficulty.LOW, profiles.find(learner.getId()).getDifficulty());
    }

    @Test
    void theSummaryCountsTurnsAndListsWhatWasMissed() {
        Learner learner = profiles.register("Dee", "newcastle", null);
        Turn first = flow.takeTurn(null, "newcastle_johnny", learner.getId(), "Hello");
        flow.takeTurn(first.conversationId(), null, null, "Pardon?");
        flow.takeTurn(first.conversationId(), null, null, "Thanks.");

        ConversationService.Summary summary = flow.summaryOf(first.conversationId());
        assertEquals("Johnny Dogs", summary.speaker());
        assertEquals("newcastle", summary.city());
        assertEquals(3, summary.yourTurns());
        assertEquals(1, summary.repeatsAskedFor());
        assertEquals(JOHNNY_1, summary.missed().get(0).line());
        assertNotNull(summary.profile());
    }

    @Test
    void aChatWithNobodySignedInHasNoProfileInItsSummary() {
        Turn first = flow.takeTurn(null, "glasgow_morag", null, "Hello");
        assertNull(flow.summaryOf(first.conversationId()).profile());
    }

    @Test
    void wrongIdsAndEmptyLinesAreRefusedBeforeAnythingIsSaved() {
        assertThrows(ResponseStatusException.class, () -> flow.takeTurn("no-such-chat", null, null, "Hello"));
        assertThrows(ResponseStatusException.class, () -> flow.takeTurn(null, "no_such_persona", null, "Hello"));
        assertThrows(ResponseStatusException.class, () -> flow.takeTurn(null, null, "no-such-learner", "Hello"));
        assertThrows(ResponseStatusException.class, () -> flow.takeTurn(null, null, null, "   "));
        assertThrows(ResponseStatusException.class, () -> flow.takeTurn(null, null, null, "x".repeat(1001)));
    }
}

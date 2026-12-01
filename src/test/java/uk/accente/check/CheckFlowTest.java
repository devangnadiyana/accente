package uk.accente.check;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.atlas.AtlasFeature;
import uk.accente.learner.FeatureProgress;
import uk.accente.learner.Learner;
import uk.accente.learner.LearnerProfile;
import uk.accente.learner.ProfileService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The listening check from start to result, through the real service and a throwaway database.
 *
 * The tests name clips by id (ncl-02, ncl-03, ncl-09) and read each clip's sentence and features
 * from the clips file. Nothing here repeats a sentence, so the tests keep passing when a local
 * speaker rewords one. The ids are the part that must not change: recordings are named after them.
 */
@SpringBootTest
@TestPropertySource("classpath:accente-test.properties")
class CheckFlowTest {

    @Autowired
    CheckService checks;

    @Autowired
    ClipLoader clips;

    @Autowired
    ProfileService profiles;

    private static List<String> ids(List<AtlasFeature> features) {
        List<String> ids = new ArrayList<>();
        for (AtlasFeature feature : features) {
            ids.add(feature.id());
        }
        return ids;
    }

    private static FeatureProgress progressOf(LearnerProfile profile, String featureId) {
        for (FeatureProgress progress : profile.course()) {
            if (progress.feature().id().equals(featureId)) {
                return progress;
            }
        }
        throw new AssertionError("no such feature in the course: " + featureId);
    }

    @Test
    void startingHandsOutTwelveClipsAndNeverTheirWords() {
        CheckService.Started started = checks.start(null, "Newcastle");

        assertEquals("newcastle", started.city());      // capitals in the city name do not matter
        assertEquals(12, started.clips().size());
        assertEquals("ncl-01", started.clips().get(0).clip());
        assertEquals("/api/check/clips/ncl-01/audio", started.clips().get(0).audioUrl());
        // true once ncl-01.mp3 has been added to the recordings folder, false until then
        assertEquals(clips.hasRecording(clips.find("ncl-01")), started.clips().get(0).recorded());
        // ClipToPlay holds the id, where to fetch the sound, and whether it is a real recording.
        // The sentence is not in it, so it cannot reach the browser before the learner has answered.
    }

    @Test
    void aCityWithNoClipsIsRefused() {
        ResponseStatusException refused = assertThrows(ResponseStatusException.class, () -> checks.start(null, "edinburgh"));
        assertEquals(HttpStatus.BAD_REQUEST, refused.getStatusCode());
        assertThrows(ResponseStatusException.class, () -> checks.start(null, null));
    }

    @Test
    void typingTheSentenceExactlyScoresFullMarksAndRevealsIt() {
        Clip clip = clips.find("ncl-03");
        CheckService.Started started = checks.start(null, "newcastle");
        CheckService.Marked marked = checks.answer(started.checkId(), clip.id(), clip.said());

        assertEquals(100, marked.score());
        assertTrue(marked.understood());
        assertTrue(marked.missedWords().isEmpty());
        assertEquals(clip.said(), marked.said());
        assertEquals(clip.plain(), marked.plain());
        assertEquals(1, marked.answered());
        assertEquals(12, marked.total());
    }

    @Test
    void theMeaningInPlainEnglishIsAlsoFullMarks() {
        Clip clip = clips.find("ncl-03");
        CheckService.Started started = checks.start(null, "newcastle");
        assertEquals(100, checks.answer(started.checkId(), clip.id(), clip.plain()).score());
    }

    @Test
    void aPoorAnswerIsNotUnderstoodAndNamesTheWordsMissed() {
        CheckService.Started started = checks.start(null, "newcastle");
        CheckService.Marked marked = checks.answer(started.checkId(), "ncl-03", "xyzzy");

        assertEquals(0, marked.score());
        assertFalse(marked.understood());
        assertFalse(marked.missedWords().isEmpty());
    }

    @Test
    void mostOfTheSentenceCountsAsUnderstoodAndHalfOfItDoesNot() {
        // The pass mark is CheckService.HEARD_AT (70). This test stands either side of it.
        Clip clip = clips.find("ncl-03");
        List<String> words = List.of(clip.plain().split(" "));
        assertTrue(words.size() >= 5, "this test needs a sentence of five words or more: " + clip.plain());

        String allButTheLastWord = String.join(" ", words.subList(0, words.size() - 1));   // 80 or more
        String theFirstHalf = String.join(" ", words.subList(0, words.size() / 2));        // 50 at best

        CheckService.Marked nearly = checks.answer(checks.start(null, "newcastle").checkId(), clip.id(), allButTheLastWord);
        assertTrue(nearly.score() >= CheckService.HEARD_AT && nearly.score() < 100, "score was " + nearly.score());
        assertTrue(nearly.understood());

        CheckService.Marked half = checks.answer(checks.start(null, "newcastle").checkId(), clip.id(), theFirstHalf);
        assertTrue(half.score() < CheckService.HEARD_AT, "score was " + half.score());
        assertFalse(half.understood());
    }

    @Test
    void nothingTypedIsAnAnswerWorthZero() {
        CheckService.Started started = checks.start(null, "newcastle");
        assertEquals(0, checks.answer(started.checkId(), "ncl-01", null).score());
        assertEquals(0, checks.answer(started.checkId(), "ncl-02", "   ").score());
    }

    @Test
    void aClipCanOnlyBeAnsweredOnce() {
        CheckService.Started started = checks.start(null, "newcastle");
        checks.answer(started.checkId(), "ncl-01", "something");

        ResponseStatusException refused = assertThrows(ResponseStatusException.class,
                () -> checks.answer(started.checkId(), "ncl-01", clips.find("ncl-01").said()));
        assertEquals(HttpStatus.CONFLICT, refused.getStatusCode());
    }

    @Test
    void wrongIdsAreRefused() {
        CheckService.Started started = checks.start(null, "newcastle");

        // a Glasgow clip in a Newcastle check, a clip that does not exist, a check that does not exist
        assertThrows(ResponseStatusException.class, () -> checks.answer(started.checkId(), "gla-01", "hello"));
        assertThrows(ResponseStatusException.class, () -> checks.answer(started.checkId(), "ncl-99", "hello"));
        assertThrows(ResponseStatusException.class, () -> checks.answer("no-such-check", "ncl-01", "hello"));
        assertThrows(ResponseStatusException.class, () -> checks.resultOf("no-such-check"));
        assertThrows(ResponseStatusException.class, () -> checks.start("no-such-learner", "newcastle"));
    }

    @Test
    void theResultAveragesTheClipsAndListsWhatToPractise() {
        CheckService.Started started = checks.start(null, "newcastle");
        checks.answer(started.checkId(), "ncl-02", clips.find("ncl-02").said());   // 100
        checks.answer(started.checkId(), "ncl-03", "");                            // 0

        CheckService.Result result = checks.resultOf(started.checkId());

        assertEquals(2, result.answered());
        assertEquals(12, result.total());
        assertFalse(result.finished());
        assertEquals(50, result.score());
        assertEquals(2, result.clips().size());
        assertEquals("ncl-02", result.clips().get(0).clip());
        assertTrue(result.clips().get(0).understood());
        assertFalse(result.clips().get(1).understood());
        // only the clip that was missed sends its features to the practice list
        assertEquals(clips.find("ncl-03").featureIds(), ids(result.toPractise()));
    }

    @Test
    void aFeatureMissedInTwoClipsIsListedOnce() {
        CheckService.Started started = checks.start(null, "newcastle");
        checks.answer(started.checkId(), "ncl-03", "");
        checks.answer(started.checkId(), "ncl-09", "");

        // every feature of the two clips, in the order met, each one once
        List<String> expected = new ArrayList<>(clips.find("ncl-03").featureIds());
        for (String featureId : clips.find("ncl-09").featureIds()) {
            if (!expected.contains(featureId)) {
                expected.add(featureId);
            }
        }
        assertEquals(expected, ids(checks.resultOf(started.checkId()).toPractise()));
    }

    @Test
    void answeringEveryClipCorrectlyFinishesTheCheckOnFullMarks() {
        CheckService.Started started = checks.start(null, "glasgow");
        for (Clip clip : clips.clipsOf("glasgow")) {
            checks.answer(started.checkId(), clip.id(), clip.said());
        }

        CheckService.Result result = checks.resultOf(started.checkId());
        assertTrue(result.finished());
        assertEquals(100, result.score());
        assertTrue(result.toPractise().isEmpty());
    }

    @Test
    void aSignedInLearnersAnswersGoIntoTheirProfile() {
        List<String> heard = clips.find("ncl-02").featureIds();
        List<String> missed = clips.find("ncl-03").featureIds();
        Learner learner = profiles.register("Asha", "newcastle", "Hindi");
        CheckService.Started started = checks.start(learner.getId(), "newcastle");
        checks.answer(started.checkId(), "ncl-02", clips.find("ncl-02").said());
        checks.answer(started.checkId(), "ncl-03", "xyzzy");

        LearnerProfile profile = profiles.profileOf(learner.getId(), "newcastle");

        for (String featureId : heard) {
            assertEquals(1, progressOf(profile, featureId).heard(), featureId);
        }
        for (String featureId : missed) {
            assertEquals(1, progressOf(profile, featureId).missed(), featureId);
            assertEquals(ProfileService.WEAK, progressOf(profile, featureId).status(), featureId);
        }
        assertEquals(Math.min(3, missed.size()), profile.weak().size());
    }

    @Test
    void anAnonymousCheckWritesNothingAboutAnyLearner() {
        Learner bystander = profiles.register("Bo", "newcastle", null);
        CheckService.Started started = checks.start(null, "newcastle");
        checks.answer(started.checkId(), "ncl-03", "xyzzy");

        assertEquals(0, profiles.profileOf(bystander.getId(), "newcastle").featuresMet());
    }
}

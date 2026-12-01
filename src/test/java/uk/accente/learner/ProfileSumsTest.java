package uk.accente.learner;

import org.junit.jupiter.api.Test;
import uk.accente.atlas.AtlasFeature;
import uk.accente.atlas.AtlasLoader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The profile's arithmetic, tested with no database: rows of evidence in, a profile out.
 * It sits in the same package as ProfileService so it can call the package-private sums.
 */
class ProfileSumsTest {

    private static final String WHO = "learner-1";
    private static final String CITY = "newcastle";

    private static Evidence row(String featureId, Evidence.Kind kind) {
        return new Evidence(WHO, CITY, featureId, kind);
    }

    private static List<String> ids(List<FeatureProgress> list) {
        List<String> ids = new ArrayList<>();
        for (FeatureProgress progress : list) {
            ids.add(progress.feature().id());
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
    void weaknessIsHalfWithNoEvidenceAndMovesWithIt() {
        assertEquals(0.5, ProfileService.weakness(0, 0.0));
        assertEquals(2.0 / 3.0, ProfileService.weakness(1, 0.0));     // one miss
        assertEquals(0.4, ProfileService.weakness(1, 2.0));           // one miss, four passes in talk
        assertEquals(0.25, ProfileService.weakness(0, 2.0));          // two clips typed correctly
    }

    @Test
    void theFourStatuses() {
        assertEquals(ProfileService.NEW, ProfileService.status(0, 0, 0.0));
        assertEquals(ProfileService.WEAK, ProfileService.status(1, 0, 0.0));
        assertEquals(ProfileService.LEARNING, ProfileService.status(1, 4, 2.0));
        assertEquals(ProfileService.LEARNING, ProfileService.status(0, 2, 2.0));   // good, but only two observations
        assertEquals(ProfileService.STRONG, ProfileService.status(0, 3, 3.0));
    }

    @Test
    void aBrandNewLearnerHasNoWeakSpotsAndStartsWithTheEasiestFeatures() throws IOException {
        List<AtlasFeature> features = new AtlasLoader().featuresOf(CITY);
        LearnerProfile profile = ProfileService.build(new Learner("Asha", CITY, null), CITY, features, List.of());

        assertEquals(features.size(), profile.featuresTotal());
        assertEquals(0, profile.featuresMet());
        assertTrue(profile.weak().isEmpty());
        assertEquals(3, profile.next().size());
        for (FeatureProgress progress : profile.next()) {
            assertEquals(1, progress.feature().level(), progress.feature().id() + " is not a level-1 feature");
            assertTrue(progress.feature().hasCues(), progress.feature().id() + " cannot be said in a chat");
        }
        assertEquals(Difficulty.MEDIUM, profile.difficulty());
    }

    @Test
    void theWorstFeatureComesFirstAndStrongOnesDropOut() throws IOException {
        List<AtlasFeature> features = new AtlasLoader().featuresOf(CITY);
        List<Evidence> rows = new ArrayList<>();
        // gan: missed twice in talk
        rows.add(row("ncl.gan", Evidence.Kind.MISSED_IN_TALK));
        rows.add(row("ncl.gan", Evidence.Kind.MISSED_IN_TALK));
        // canny: missed once in the check, then typed correctly once
        rows.add(row("ncl.canny", Evidence.Kind.MISSED_IN_CHECK));
        rows.add(row("ncl.canny", Evidence.Kind.HEARD_IN_CHECK));
        // aye: typed correctly three times
        rows.add(row("ncl.aye", Evidence.Kind.HEARD_IN_CHECK));
        rows.add(row("ncl.aye", Evidence.Kind.HEARD_IN_CHECK));
        rows.add(row("ncl.aye", Evidence.Kind.HEARD_IN_CHECK));

        LearnerProfile profile = ProfileService.build(new Learner("Asha", CITY, null), CITY, features, rows);

        assertEquals(List.of("ncl.gan", "ncl.canny"), ids(profile.weak()));
        assertEquals(ProfileService.WEAK, progressOf(profile, "ncl.gan").status());
        assertEquals(2, progressOf(profile, "ncl.gan").missed());
        assertEquals(ProfileService.STRONG, progressOf(profile, "ncl.aye").status());
        assertEquals(3, profile.featuresMet());
        assertEquals(1, profile.featuresStrong());
        // features already met are never offered as "next"
        assertTrue(!ids(profile.next()).contains("ncl.gan") && !ids(profile.next()).contains("ncl.aye"));
    }

    @Test
    void carryingOnInAChatCountsForLessThanTypingAClipCorrectly() throws IOException {
        List<AtlasFeature> features = new AtlasLoader().featuresOf(CITY);
        List<Evidence> talk = List.of(row("ncl.pet", Evidence.Kind.MISSED_IN_TALK), row("ncl.pet", Evidence.Kind.PASSED_IN_TALK));
        List<Evidence> check = List.of(row("ncl.pet", Evidence.Kind.MISSED_IN_TALK), row("ncl.pet", Evidence.Kind.HEARD_IN_CHECK));

        double afterTalk = progressOf(ProfileService.build(new Learner("A", CITY, null), CITY, features, talk), "ncl.pet").weakness();
        double afterCheck = progressOf(ProfileService.build(new Learner("A", CITY, null), CITY, features, check), "ncl.pet").weakness();

        assertTrue(afterCheck < afterTalk, "check " + afterCheck + " should be lower than talk " + afterTalk);
    }
}

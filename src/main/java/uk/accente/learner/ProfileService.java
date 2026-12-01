package uk.accente.learner;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.atlas.AtlasFeature;
import uk.accente.atlas.AtlasLoader;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Looks after learners: signs them up, writes down what is observed about them,
 * and works out their profile from those observations.
 */
@Service
public class ProfileService {

    public static final String NEW = "new";
    public static final String WEAK = "weak";
    public static final String LEARNING = "learning";
    public static final String STRONG = "strong";

    // Carrying on in a chat is worth half of typing a clip correctly, because people often
    // carry on without having understood.
    static final double CREDIT_FOR_PASSING_IN_TALK = 0.5;
    static final double CREDIT_FOR_HEARING_IN_CHECK = 1.0;

    private final LearnerRepository learners;
    private final EvidenceRepository evidence;
    private final AtlasLoader atlas;

    public ProfileService(LearnerRepository learners, EvidenceRepository evidence, AtlasLoader atlas) {
        this.learners = learners;
        this.evidence = evidence;
        this.atlas = atlas;
    }

    /** Signs a new learner up. The city must be one the Atlas covers. */
    public Learner register(String name, String city, String firstLanguage) {
        String target = city == null ? "" : city.trim().toLowerCase(Locale.ROOT);
        if (!atlas.knows(target)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Choose a city we cover. Available: " + atlas.cities());
        }
        return learners.save(new Learner(tidy(name), target, tidy(firstLanguage)));
    }

    public Learner find(String learnerId) {
        if (learnerId == null || learnerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Learner not found: no id was given");
        }
        return learners.findById(learnerId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Learner not found: " + learnerId));
    }

    /** Writes one line in the ledger for each feature. */
    public void record(String learnerId, String city, List<AtlasFeature> features, Evidence.Kind kind) {
        for (AtlasFeature feature : features) {
            evidence.save(new Evidence(learnerId, city, feature.id(), kind));
        }
    }

    /** Tells the difficulty dial about one more turn, and saves whatever it decides. */
    public Difficulty noteTurn(String learnerId, boolean askedForRepeat) {
        Learner learner = find(learnerId);
        learner.apply(DifficultyDial.after(learner.getDifficulty(), learner.getRecentTurns(), askedForRepeat));
        learners.save(learner);
        return learner.getDifficulty();
    }

    public LearnerProfile profileOf(String learnerId, String city) {
        Learner learner = find(learnerId);
        String target = city == null ? learner.getCity() : city.toLowerCase(Locale.ROOT);
        return build(learner, target, atlas.featuresOf(target), evidence.findByLearnerIdAndCity(learnerId, target));
    }

    public long countLearners() {
        return learners.count();
    }

    public long countLearners(String city) {
        return learners.countByCity(city);
    }

    // ------------------------------------------------------------------------------------------
    // The sums. Everything below uses only what is passed in, with no database, so it is easy
    // to test.
    // ------------------------------------------------------------------------------------------

    /** Adds the ledger up into a profile. */
    static LearnerProfile build(Learner learner, String city, List<AtlasFeature> features, List<Evidence> rows) {
        Map<String, Integer> missed = new HashMap<>();
        Map<String, Integer> heard = new HashMap<>();
        Map<String, Double> credit = new HashMap<>();
        for (Evidence row : rows) {
            String id = row.getFeatureId();
            switch (row.getKind()) {
                case MISSED_IN_TALK, MISSED_IN_CHECK -> missed.merge(id, 1, Integer::sum);
                case PASSED_IN_TALK -> {
                    heard.merge(id, 1, Integer::sum);
                    credit.merge(id, CREDIT_FOR_PASSING_IN_TALK, Double::sum);
                }
                case HEARD_IN_CHECK -> {
                    heard.merge(id, 1, Integer::sum);
                    credit.merge(id, CREDIT_FOR_HEARING_IN_CHECK, Double::sum);
                }
            }
        }

        List<FeatureProgress> course = new ArrayList<>();
        int met = 0;
        int strong = 0;
        for (AtlasFeature feature : features) {
            int m = missed.getOrDefault(feature.id(), 0);
            int h = heard.getOrDefault(feature.id(), 0);
            double c = credit.getOrDefault(feature.id(), 0.0);
            String status = status(m, h, c);
            if (!status.equals(NEW)) {
                met++;
            }
            if (status.equals(STRONG)) {
                strong++;
            }
            course.add(new FeatureProgress(feature, m, h, round(weakness(m, c)), status));
        }

        // weak: missed at least once and not yet strong; the worst first.
        List<FeatureProgress> weak = new ArrayList<>();
        for (FeatureProgress p : course) {
            if (p.missed() > 0 && !p.status().equals(STRONG)) {
                weak.add(p);
            }
        }
        weak.sort(Comparator.comparingDouble(FeatureProgress::weakness).reversed()
                .thenComparing(Comparator.comparingInt(FeatureProgress::missed).reversed()));

        // next: never met, and has cues so the character can actually say it; easiest level first.
        // List.sort keeps the file order for features on the same level.
        List<FeatureProgress> next = new ArrayList<>();
        for (FeatureProgress p : course) {
            if (p.status().equals(NEW) && p.feature().hasCues()) {
                next.add(p);
            }
        }
        next.sort(Comparator.comparingInt(p -> p.feature().level()));

        return new LearnerProfile(learner.getId(), city, learner.getDifficulty(), learner.getDifficulty().speed(),
                features.size(), met, strong, firstThree(weak), firstThree(next), course);
    }

    /**
     * 0.0 to 1.0, higher = worse.
     *
     *     weakness = (missed + 1) / (missed + credit + 2)
     *
     * The +1 and +2 stop one observation from deciding everything (Laplace smoothing).
     * With no evidence the answer is 0.5, meaning "not known yet". One miss gives 0.67.
     * One miss and four passes in conversation give 0.4.
     */
    static double weakness(int missed, double credit) {
        return (missed + 1.0) / (missed + credit + 2.0);
    }

    static String status(int missed, int heard, double credit) {
        if (missed + heard == 0) {
            return NEW;
        }
        double weakness = weakness(missed, credit);
        if (missed > 0 && weakness >= 0.5) {
            return WEAK;
        }
        if (missed + heard >= 3 && weakness <= 0.3) {
            return STRONG;
        }
        return LEARNING;
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static List<FeatureProgress> firstThree(List<FeatureProgress> list) {
        return List.copyOf(list.subList(0, Math.min(3, list.size())));
    }

    /** Trims a typed value and turns "nothing typed" into null. */
    private static String tidy(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() > 80 ? trimmed.substring(0, 80) : trimmed;
    }
}

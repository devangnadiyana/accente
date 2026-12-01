package uk.accente.check;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.atlas.AtlasFeature;
import uk.accente.atlas.AtlasLoader;
import uk.accente.data.AllOrNothing;
import uk.accente.learner.Evidence;
import uk.accente.learner.ProfileService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The three-minute listening check: hear a sentence, type what was understood, get a mark.
 *
 * Three steps, three methods:
 *   start     opens a sitting and hands out the clips to play (the sound, never the words)
 *   answer    marks one typed answer, then reveals what was actually said
 *   resultOf  the overall mark and the Atlas features to practise
 *
 * It is the way into the product and the way it measures progress. Anyone can take it without signing
 * up, and a signed-in learner's answers also feed their profile, so their first conversation
 * already knows where they are weak.
 */
@Service
public class CheckService {

    /** A clip scored at or above this counts as understood. */
    public static final int HEARD_AT = 70;

    private final ClipLoader clips;
    private final Scorer scorer;
    private final ListeningCheckRepository checks;
    private final ClipAnswerRepository answers;
    private final ProfileService profiles;
    private final AtlasLoader atlas;
    private final AllOrNothing allOrNothing;

    public CheckService(ClipLoader clips, Scorer scorer, ListeningCheckRepository checks,
                        ClipAnswerRepository answers, ProfileService profiles, AtlasLoader atlas,
                        AllOrNothing allOrNothing) {
        this.clips = clips;
        this.scorer = scorer;
        this.checks = checks;
        this.answers = answers;
        this.profiles = profiles;
        this.atlas = atlas;
        this.allOrNothing = allOrNothing;
    }

    /**
     * recorded  true = a local speaker's recording; false = the stand-in voice reading the
     *           sentence, so the screen can say so.
     */
    public record ClipToPlay(String clip, String audioUrl, boolean recorded) {
    }

    public record Started(String checkId, String city, List<ClipToPlay> clips) {
    }

    public Started start(String learnerId, String city) {
        String target = city == null ? "" : city.trim().toLowerCase(Locale.ROOT);
        List<Clip> forCity = clips.clipsOf(target);
        if (forCity.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "There is no listening check for that city yet. Available: " + atlas.cities());
        }
        String who = learnerId == null || learnerId.isBlank() ? null : profiles.find(learnerId).getId();
        ListeningCheck check = checks.save(new ListeningCheck(who, target));

        List<ClipToPlay> toPlay = new ArrayList<>();
        for (Clip clip : forCity) {
            toPlay.add(new ClipToPlay(clip.id(), "/api/check/clips/" + clip.id() + "/audio", clips.hasRecording(clip)));
        }
        return new Started(check.getId(), target, toPlay);
    }

    /** The mark for one answer, with the reveal: what was said and what it means. */
    public record Marked(String clip, int score, boolean understood, List<String> missedWords,
                         String said, String plain, int answered, int total) {
    }

    public Marked answer(String checkId, String clipId, String typed) {
        ListeningCheck check = findCheck(checkId);
        Clip clip = clips.find(clipId);
        if (clip == null || !clip.city().equals(check.getCity())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "That clip is not part of this check: " + clipId);
        }
        if (answers.existsByCheckIdAndClipId(checkId, clipId)) {
            // 409 Conflict. A second answer after seeing the reveal would poison the profile.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "That clip has already been answered.");
        }

        String text = tidy(typed);
        Scorer.Score mark = scorer.score(text, clip.said(), clip.plain());
        boolean understood = mark.score() >= HEARD_AT;

        // The answer and what it says about the learner are saved together or not at all.
        allOrNothing.write(() -> {
            answers.save(new ClipAnswer(checkId, clipId, text, mark.score()));
            if (check.getLearnerId() != null) {
                profiles.record(check.getLearnerId(), check.getCity(), atlas.findAll(clip.featureIds()),
                        understood ? Evidence.Kind.HEARD_IN_CHECK : Evidence.Kind.MISSED_IN_CHECK);
            }
        });

        int answered = answers.findByCheckIdOrderByIdAsc(checkId).size();
        return new Marked(clipId, mark.score(), understood, mark.missed(), clip.said(), clip.plain(),
                answered, clips.clipsOf(check.getCity()).size());
    }

    public record ClipResult(String clip, int score, boolean understood, String typed, String said, String plain) {
    }

    public record Result(String checkId, String city, int answered, int total, boolean finished, int score,
                         List<ClipResult> clips, List<AtlasFeature> toPractise) {
    }

    public Result resultOf(String checkId) {
        ListeningCheck check = findCheck(checkId);
        List<ClipAnswer> given = answers.findByCheckIdOrderByIdAsc(checkId);
        int total = clips.clipsOf(check.getCity()).size();

        List<ClipResult> results = new ArrayList<>();
        // A feature is worth practising if any clip that tested it was not understood.
        // The map keeps one entry per feature id, so a feature tested by two clips appears once.
        Map<String, AtlasFeature> toPractise = new HashMap<>();
        List<String> order = new ArrayList<>();
        int sum = 0;
        for (ClipAnswer one : given) {
            Clip clip = clips.find(one.getClipId());
            if (clip == null) {
                continue; // the clip was removed from the file after this answer was given
            }
            boolean understood = one.getScore() >= HEARD_AT;
            sum += one.getScore();
            results.add(new ClipResult(clip.id(), one.getScore(), understood, one.getTyped(), clip.said(), clip.plain()));
            if (!understood) {
                for (AtlasFeature feature : atlas.findAll(clip.featureIds())) {
                    if (toPractise.put(feature.id(), feature) == null) {
                        order.add(feature.id());
                    }
                }
            }
        }

        List<AtlasFeature> practise = new ArrayList<>();
        for (String id : order) {
            practise.add(toPractise.get(id));
        }
        // The overall mark is the average of the clips answered so far.
        int score = results.isEmpty() ? 0 : Math.round((float) sum / results.size());
        return new Result(checkId, check.getCity(), results.size(), total, results.size() >= total, score, results, practise);
    }

    public ListeningCheck findCheck(String checkId) {
        if (checkId == null || checkId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Listening check not found: no id was given");
        }
        return checks.findById(checkId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Listening check not found: " + checkId));
    }

    /** Trims what was typed, turns "nothing" into an empty answer, and cuts off an essay. */
    private static String tidy(String typed) {
        if (typed == null) {
            return "";
        }
        String trimmed = typed.trim();
        return trimmed.length() > 1000 ? trimmed.substring(0, 1000) : trimmed;
    }

    public long countStarted(String city) {
        return checks.countByCity(city);
    }

    public long countAnswers() {
        return answers.count();
    }
}

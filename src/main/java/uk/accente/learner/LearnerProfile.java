package uk.accente.learner;

import java.util.List;

/**
 * Everything the app knows about one learner and one city, worked out fresh each time it is asked for.
 *
 * weak    up to three features they have missed, worst first. The character recycles these.
 * next    up to three features they have never met, easiest first. The character introduces these.
 * course  every feature of the city with this learner's progress: the full map for the screen.
 *
 * "weak" and "next" are what make the course charted, not random: each conversation is
 * pointed at specific features, and "course" shows how much of the accent has been covered.
 */
public record LearnerProfile(String learnerId, String city, Difficulty difficulty, double speed,
                             int featuresTotal, int featuresMet, int featuresStrong,
                             List<FeatureProgress> weak, List<FeatureProgress> next,
                             List<FeatureProgress> course) {
}

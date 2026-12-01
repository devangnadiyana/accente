package uk.accente.learner;

import uk.accente.atlas.AtlasFeature;

/**
 * How one learner is doing on one Atlas feature.
 *
 * missed    times they did not follow it
 * heard     times they did (in a clip) or seemed to (carried on in a chat)
 * weakness  0.0 to 1.0, higher = worse. See ProfileService.weakness for the sum.
 * status    "new", "weak", "learning" or "strong"
 */
public record FeatureProgress(AtlasFeature feature, int missed, int heard, double weakness, String status) {
}

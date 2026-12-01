package uk.accente.learner;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * One observation about one learner and one Atlas feature. One row of the "evidence" table.
 *
 * It works like a ledger. The app never stores "this learner is weak at 'dinnae'". It stores
 * what it saw, one row each, and works the profile out by adding the rows up. Rows are only
 * ever added, never edited, so the history is still there if the scoring rules change.
 *
 * There are four kinds of observation, and they are not equally strong:
 *
 *   MISSED_IN_TALK   the feature was in a line and they asked for a repeat
 *   PASSED_IN_TALK   the feature was in a line and they carried on. Weak evidence: people
 *                    often carry on without understanding, to avoid asking again.
 *   MISSED_IN_CHECK  the feature was in a recorded clip and they typed it wrongly
 *   HEARD_IN_CHECK   ... and they typed it correctly. Strong evidence.
 */
@Entity
@Table(name = "evidence")
public class Evidence {

    public enum Kind {
        MISSED_IN_TALK, PASSED_IN_TALK, MISSED_IN_CHECK, HEARD_IN_CHECK
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String learnerId;
    private String city;
    private String featureId;

    // Stored as the word ("MISSED_IN_TALK"), as plain text. Learner.difficulty explains why.
    @Column(length = 30)
    private String kind;

    private Instant createdAt;

    protected Evidence() {
    }

    public Evidence(String learnerId, String city, String featureId, Kind kind) {
        this.learnerId = learnerId;
        this.city = city;
        this.featureId = featureId;
        this.kind = kind.name();
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getLearnerId() {
        return learnerId;
    }

    public String getCity() {
        return city;
    }

    public String getFeatureId() {
        return featureId;
    }

    public Kind getKind() {
        return Kind.valueOf(kind);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

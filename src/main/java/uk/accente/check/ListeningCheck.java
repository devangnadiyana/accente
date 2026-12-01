package uk.accente.check;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * One sitting of the listening check. One row of the "listening_checks" table.
 *
 * (The table can't be called "check": that word is reserved in SQL.)
 *
 * learnerId may be null. The check on the public front page is open to anyone, with no sign-up,
 * so that people who would never admit to struggling can find out in private.
 */
@Entity
@Table(name = "listening_checks")
public class ListeningCheck {

    @Id
    private String id;
    private String learnerId;
    private String city;
    private Instant startedAt;

    protected ListeningCheck() {
    }

    public ListeningCheck(String learnerId, String city) {
        this.id = UUID.randomUUID().toString();
        this.learnerId = learnerId;
        this.city = city;
        this.startedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getLearnerId() {
        return learnerId;
    }

    public String getCity() {
        return city;
    }

    public Instant getStartedAt() {
        return startedAt;
    }
}

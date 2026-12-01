package uk.accente.learner;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * One person using the app. One row of the "learners" table.
 *
 * There is no password. The id is a long random string that the browser keeps and sends back
 * with each request. Nobody can guess it, so whoever has it is treated as that learner. That is
 * enough for version 1; real accounts with email come later.
 *
 * Almost nothing personal is stored: a first name if they give one, the city they are heading
 * for, their first language if they give it. No email, no audio.
 */
@Entity
@Table(name = "learners")
public class Learner {

    @Id
    private String id;

    @Column(length = 80)
    private String name;

    private String city;

    @Column(length = 80)
    private String firstLanguage;

    // The column holds the word "LOW", "MEDIUM" or "HIGH" as ordinary text, and getDifficulty()
    // turns the word back into the enum. JPA can store an enum field directly, but then the
    // database also keeps its own list of the words it will accept, and that list is not
    // updated when a new value is added to the enum later. The first row to use the new value
    // is then refused. Plain text has no such trap.
    @Column(length = 20)
    private String difficulty;

    // The DifficultyDial's memory of the last ten turns, e.g. "0010010001".
    @Column(length = 20)
    private String recentTurns;

    private Instant createdAt;

    protected Learner() {
    }

    public Learner(String name, String city, String firstLanguage) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.city = city;
        this.firstLanguage = firstLanguage;
        this.difficulty = Difficulty.MEDIUM.name();
        this.recentTurns = "";
        this.createdAt = Instant.now();
    }

    /** Takes what the DifficultyDial decided and stores it on this learner. */
    public void apply(DifficultyDial.Reading reading) {
        this.difficulty = reading.difficulty().name();
        this.recentTurns = reading.window();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getFirstLanguage() {
        return firstLanguage;
    }

    public Difficulty getDifficulty() {
        return Difficulty.valueOf(difficulty);
    }

    public String getRecentTurns() {
        return recentTurns;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

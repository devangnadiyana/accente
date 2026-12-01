package uk.accente.learner;

/**
 * How hard the character makes a conversation for one learner.
 *
 *   speed  how fast the voice talks (1.0 = normal)
 *   brief  the sentence added to the character's instructions
 */
public enum Difficulty {

    LOW(0.85, "Easy. At most one dialect word or feature per turn; everything else in plain, clear English in your own accent. Short sentences."),
    MEDIUM(1.0, "Medium. Two or three dialect features per turn. The meaning should be clear from the situation."),
    HIGH(1.1, "Hard. Speak as you would to a local: several features in a sentence, idioms, quick changes of topic.");

    private final double speed;
    private final String brief;

    Difficulty(double speed, String brief) {
        this.speed = speed;
        this.brief = brief;
    }

    public double speed() {
        return speed;
    }

    public String brief() {
        return brief;
    }

    /** One step easier. LOW stays LOW. */
    public Difficulty easier() {
        return this == HIGH ? MEDIUM : LOW;
    }

    /** One step harder. HIGH stays HIGH. */
    public Difficulty harder() {
        return this == LOW ? MEDIUM : HIGH;
    }
}

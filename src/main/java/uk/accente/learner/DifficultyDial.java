package uk.accente.learner;

/**
 * Turns the difficulty down when the learner is drowning and up when they are coasting.
 *
 * People learn fastest at the edge of what they can follow. Too easy teaches nothing; too hard
 * teaches despair. So the app keeps a short memory of the learner's recent turns:
 *
 *   window = "0010010001"     one character per turn, newest on the right
 *                             '1' = they asked for a repeat, '0' = they carried on
 *
 * and applies two rules:
 *   - 4 or more repeats in the last 10 turns  -> one step easier
 *   - a full 10 turns with at most 1 repeat   -> one step harder
 *
 * After any change the memory is wiped, on purpose: without that gap the dial would flip up
 * and down on every turn. (The name for this is hysteresis.)
 *
 * No database and no Spring in here. Values go in and a value comes back, so it is easy to test.
 */
public final class DifficultyDial {

    public static final int WINDOW = 10;
    public static final int EASIER_AT = 4;
    public static final int HARDER_AT = 1;

    /** What the dial says after a turn: the difficulty to use, and the memory to keep. */
    public record Reading(Difficulty difficulty, String window) {
    }

    private DifficultyDial() {
    }

    public static Reading after(Difficulty current, String window, boolean askedForRepeat) {
        String memory = (window == null ? "" : window) + (askedForRepeat ? '1' : '0');
        if (memory.length() > WINDOW) {
            memory = memory.substring(memory.length() - WINDOW); // keep only the newest ten
        }

        int repeats = 0;
        for (char turn : memory.toCharArray()) {
            if (turn == '1') {
                repeats++;
            }
        }

        if (repeats >= EASIER_AT && current != Difficulty.LOW) {
            return new Reading(current.easier(), "");
        }
        if (memory.length() == WINDOW && repeats <= HARDER_AT && current != Difficulty.HIGH) {
            return new Reading(current.harder(), "");
        }
        return new Reading(current, memory);
    }
}

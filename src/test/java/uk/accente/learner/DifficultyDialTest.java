package uk.accente.learner;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DifficultyDialTest {

    /** Plays a string of turns through the dial: '1' = asked for a repeat, '0' = carried on. */
    private static DifficultyDial.Reading play(Difficulty start, String turns) {
        DifficultyDial.Reading reading = new DifficultyDial.Reading(start, "");
        for (char turn : turns.toCharArray()) {
            reading = DifficultyDial.after(reading.difficulty(), reading.window(), turn == '1');
        }
        return reading;
    }

    @Test
    void fourRepeatsMakeItEasierStraightAway() {
        DifficultyDial.Reading reading = play(Difficulty.MEDIUM, "1111");
        assertEquals(Difficulty.LOW, reading.difficulty());
        assertEquals("", reading.window());      // the memory is wiped after a change
    }

    @Test
    void threeRepeatsAreNotEnough() {
        assertEquals(Difficulty.MEDIUM, play(Difficulty.MEDIUM, "0101010").difficulty());
    }

    @Test
    void tenCleanTurnsMakeItHarder() {
        assertEquals(Difficulty.MEDIUM, play(Difficulty.MEDIUM, "000000000").difficulty());   // nine: not yet
        assertEquals(Difficulty.HIGH, play(Difficulty.MEDIUM, "0000000000").difficulty());    // ten
    }

    @Test
    void oneRepeatInTenStillCountsAsCoasting() {
        assertEquals(Difficulty.HIGH, play(Difficulty.MEDIUM, "0000100000").difficulty());
    }

    @Test
    void itCannotGoBelowLowOrAboveHigh() {
        assertEquals(Difficulty.LOW, play(Difficulty.LOW, "1111111111").difficulty());
        assertEquals(Difficulty.HIGH, play(Difficulty.HIGH, "00000000000000000000").difficulty());
    }

    @Test
    void theMemoryNeverHoldsMoreThanTenTurns() {
        // LOW cannot get easier, so nothing wipes the memory; it must still stop growing
        assertEquals(10, play(Difficulty.LOW, "110110110110110").window().length());
    }

    @Test
    void afterAChangeItNeedsFreshEvidenceToChangeAgain() {
        // HIGH -> four repeats -> MEDIUM, and the memory starts again from nothing.
        // Three more repeats are not enough to drop a second time.
        assertEquals(Difficulty.MEDIUM, play(Difficulty.HIGH, "1111" + "111").difficulty());
        // A fourth one is.
        assertEquals(Difficulty.LOW, play(Difficulty.HIGH, "1111" + "1111").difficulty());
    }

    @Test
    void eachSettingHasItsOwnSpeed() {
        assertEquals(0.85, Difficulty.LOW.speed());
        assertEquals(1.0, Difficulty.MEDIUM.speed());
        assertEquals(1.1, Difficulty.HIGH.speed());
    }
}

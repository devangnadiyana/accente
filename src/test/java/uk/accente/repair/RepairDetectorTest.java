package uk.accente.repair;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RepairDetectorTest {

    // ---- the basic cases ----

    @Test
    void aBareSorryIsARepairRequest() throws IOException {
        RepairDetector r = new RepairDetector();
        assertTrue(r.isRepair("sorry"));
    }

    @Test
    void test2() throws IOException{
        RepairDetector r = new RepairDetector();
        assertFalse(r.isRepair("which bed"));
    }

    @Test
    void test3() throws IOException{
        RepairDetector r = new RepairDetector();
        assertTrue(r.isRepair("PARDON"));
    }
    @Test
    void test4() throws IOException{
        RepairDetector r = new RepairDetector();
        assertFalse(r.isRepair("sorry, no pasta"));
    }

    // ---- phrases from Sorry.txt, and punctuation added by speech-to-text ----

    @Test
    void theWholeListWasLoadedFromTheFile() throws IOException {
        RepairDetector r = new RepairDetector();
        assertTrue(r.size() > 3000, "expected the full phrase list, found " + r.size());
    }

    @Test
    void punctuationFromTheSpeechToTextServiceDoesNotMatter() throws IOException {
        RepairDetector r = new RepairDetector();
        assertTrue(r.isRepair("Sorry?"));
        assertTrue(r.isRepair("Pardon me!"));
        assertTrue(r.isRepair("  what?  "));
    }

    @Test
    void aStrongPhraseCountsInsideALongerSentence() throws IOException {
        RepairDetector r = new RepairDetector();
        assertTrue(r.isRepair("Wait, could you say that again please?"));
        assertTrue(r.isRepair("I'm sorry, I didn't catch the last bit"));
        assertTrue(r.isRepair("Hmm, what do you mean by messages?"));
    }

    @Test
    void ordinaryAnswersAreNotRepairs() throws IOException {
        RepairDetector r = new RepairDetector();
        assertFalse(r.isRepair("Yes, I'll see him now."));
        assertFalse(r.isRepair("I'll repeat that blood test in the morning."));
        assertFalse(r.isRepair("Sorry I'm late, the bus was full."));
        assertFalse(r.isRepair(""));
        assertFalse(r.isRepair(null));
    }
}

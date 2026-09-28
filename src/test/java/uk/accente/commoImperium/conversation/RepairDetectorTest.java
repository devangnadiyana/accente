package uk.accente.commoImperium.conversation;

import org.junit.jupiter.api.Test;
import uk.accente.commoImperium.repair.RepairDetector;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RepairDetectorTest {
    @Test
    void test() throws IOException {
        RepairDetector r = new RepairDetector();
       assertTrue(r.isRepair("sorry"));
//the user sends a reply to morag
//the reply also gets saved in a var i create here along withe u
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
}

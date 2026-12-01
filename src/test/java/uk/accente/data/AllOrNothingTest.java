package uk.accente.data;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import uk.accente.Persona;
import uk.accente.conversation.Conversation;
import uk.accente.conversation.ConversationRecords;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Proof that "all or nothing" is true, against a real (throwaway) database.
 *
 * The second test is the one that matters. It saves a line, then fails on purpose, then looks
 * in the database. If the transaction works, the line is gone again.
 */
@SpringBootTest
@TestPropertySource("classpath:accente-test.properties")
class AllOrNothingTest {

    @Autowired
    AllOrNothing allOrNothing;

    @Autowired
    ConversationRecords records;

    private final Persona p = new Persona("test_morag", "Morag", "Glasgow", "Nurse", "You are Morag.");

    @Test
    void whenEveryWriteWorksEveryWriteIsKept() {
        Conversation chat = records.addConversation(p);

        allOrNothing.write(() -> {
            records.addMessage(chat, "user", "one");
            records.addMessage(chat, "assistant", "two");
        });

        assertEquals(2, records.messagesOf(chat).size());
    }

    @Test
    void whenOneWriteFailsTheEarlierOnesAreUndone() {
        Conversation chat = records.addConversation(p);

        assertThrows(IllegalStateException.class, () -> allOrNothing.write(() -> {
            records.addMessage(chat, "user", "this line is saved first...");
            throw new IllegalStateException("...and then something goes wrong");
        }));

        assertEquals(0, records.messagesOf(chat).size());
    }
}

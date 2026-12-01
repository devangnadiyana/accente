package uk.accente.conversation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.Persona;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The chat store, tested against a real (throwaway) database. */
@SpringBootTest
@TestPropertySource("classpath:accente-test.properties")
public class ConversationRecordsTest {

    @Autowired
    ConversationRecords c;

    private final Persona p = new Persona("test_morag", "Morag", "Glasgow", "Nurse", "You are Morag.");

    @Test
    void testRoleOrder(){
        Conversation convo = c.addConversation(p);

        c.addMessage(convo, "assistant", "tom");
        c.addMessage(convo, "user", "tommy");

        assertEquals("user", c.messagesOf(convo).get(1).getRole());}

    @Test
    void checkID(){
        assertThrows(ResponseStatusException.class, () -> c.findConvoRecord("junior doggy"));}

    @Test
    void aSavedConversationCanBeFoundAgainById() {
        Conversation saved = c.addConversation(p, null);
        Conversation found = c.findConvoRecord(saved.getId());
        assertEquals(saved.getId(), found.getId());
        assertEquals("test_morag", found.getPersonaId());
    }

    @Test
    void lastAssistantLineWalksBackwardsPastTheLearnersLines() {
        Conversation convo = c.addConversation(p);
        assertNull(c.lastAssistantLine(c.messagesOf(convo)));          // nobody has spoken

        c.addMessage(convo, "user", "hello");
        assertNull(c.lastAssistantLine(c.messagesOf(convo)));          // only the learner has spoken

        c.addMessage(convo, "assistant", "first line");
        c.addMessage(convo, "user", "ok");
        c.addMessage(convo, "assistant", "second line");
        c.addMessage(convo, "user", "sorry?");
        assertEquals("second line", c.lastAssistantLine(c.messagesOf(convo)));
    }

    @Test
    void aBreakdownKeepsItsAtlasTags() {
        Conversation convo = c.addConversation(p);
        c.addBreakdown(convo, "glasgow", "sorry?", "Ah'm away tae get the messages.", List.of("gla.away", "gla.messages"));

        assertEquals(1, c.breakdownsOf(convo).size());
        assertEquals(List.of("gla.away", "gla.messages"), c.breakdownsOf(convo).get(0).featureIdList());
        assertEquals("sorry?", c.breakdownsOf(convo).get(0).getTriggerLine());
    }

    @Test
    void aLearnersChatsComeBackNewestFirst() throws InterruptedException {
        String learner = "learner-" + java.util.UUID.randomUUID();   // a made-up id nobody else is using
        Conversation older = c.addConversation(p, learner);
        Thread.sleep(5);   // 5 ms, so the two start times cannot be equal
        Conversation newer = c.addConversation(p, learner);
        c.addConversation(p, "someone-else");

        List<Conversation> found = c.conversationsOf(learner);

        assertEquals(2, found.size());
        assertEquals(newer.getId(), found.get(0).getId());
        assertEquals(older.getId(), found.get(1).getId());
    }

    @Test
    void twoConversationsNeverSeeEachOthersLines() {
        Conversation one = c.addConversation(p);
        Conversation two = c.addConversation(p);
        c.addMessage(one, "user", "only in the first");

        assertEquals(1, c.messagesOf(one).size());
        assertEquals(0, c.messagesOf(two).size());
    }
}

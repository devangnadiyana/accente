package uk.accente.commoImperium.conversation;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import uk.accente.commoImperium.Persona;
import uk.accente.commoImperium.conversation.Message;
import uk.accente.commoImperium.persona.*;
public class ConversationRecordsTest {
    @Test
    void testRoleOrder(){
        ConversationRecords c = new ConversationRecords();

        Persona p = new Persona("test_morag", "Morag", "Glasgow", "Nurse", "You are Morag.");
        Conversation convo = c.addConversation(p);

        convo.addMessages(new Message("assistant", "tom"));
        convo.addMessages(new Message("user", "tommy"));

        assertEquals("user", convo.getMessages().get(1).role());}

    @Test
    void checkID(){
        ConversationRecords c = new ConversationRecords();
        assertThrows(ResponseStatusException.class, () -> c.findConvoRecord("junior doggy"));}
    
    }


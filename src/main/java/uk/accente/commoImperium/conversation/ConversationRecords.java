package uk.accente.commoImperium.conversation;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.commoImperium.*;
import uk.accente.commoImperium.conversation.Conversation;
import org.springframework.stereotype.Service;
import uk.accente.commoImperium.conversation.Conversation;
import uk.accente.commoImperium.Persona;
import uk.accente.commoImperium.conversation.Message;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service//
public class ConversationRecords {
    //Conversation.id;
    //Conversation.personaid
    ConcurrentHashMap<String, Conversation> threadStore = new ConcurrentHashMap<>();//many requests can come at the same time to find a thread by id so concurrent will help

    public Conversation addConversation(Persona persona) {
        Conversation c = new Conversation(persona);
            threadStore.put(c.getId(), c);
            return c;

    }

   /* ConcurrentHashMap<String, Conversation> getThreadStore() {
        //threadStore.put(Conversation.id, Conversation.personaid);better to keep this commeted as its literally handing out the entire data
        return threadStore;
    }*/

    public Conversation findConvoRecord(String requestedId){
        Conversation c = threadStore.get(requestedId);
        if(c == null){
            System.out.print(requestedId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found" + requestedId);
        }
        return c;
    }
}


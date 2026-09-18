package uk.accente.commoImperium.conversation;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.commoImperium.*;
import uk.accente.commoImperium.conversation.Conversation;
import org.springframework.stereotype.Service;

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
/*
@GetMapping("/api/reply")
public Map<String, Object> reply(
        @RequestParam(required = false) String conversation,
        @RequestParam(defaultValue = "glasgow_morag") String persona,
        @RequestParam String text) {

    // 1. new or continuing?
    Conversation c;
    if (conversation == null) {
        Persona p = character.get(persona);        // look up the character
        c = threadDirectory.addConversation(p);    // create a fresh conversation
    } else {
        c = threadDirectory.findConvoRecord(conversation);  // fetch existing (404 if bogus)
    }

    // 2. record the learner's line
    c.addMessages(new Message("user", text));

    // 3. ask the AI: persona + full transcript
    String reply = characterFeatures.reply(c.getPersona(), c.getMessages());

    // 4. record the AI's reply (or she forgets herself, and Anthropic rejects it)
    c.addMessages(new Message("assistant", reply));

    // 5. hand back the id + both lines
    return Map.of(
            "conversationId", c.getId(),
            "you", text,
            "morag", reply
    );
}
 */


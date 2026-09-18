package uk.accente.commoImperium.conversation;

import uk.accente.commoImperium.Persona;

import java.util.ArrayList;
import java.util.UUID;

public class Conversation {

    private final String id;//convo thread id
    Persona personaId;//id of the character morag/ed
    ArrayList<Message> messages;// message containg the record message(role and text), idea is once a message comes it gets in this arraylist, role being the chararcters
    private Persona persona;

    public Conversation(Persona personaId) {
        this.id= UUID.randomUUID().toString();
        //this.ID = id.toString();
        this.personaId = personaId;
        this.messages = new ArrayList<>();//this not in the bracket because the list is made on the spot not like a value and the variable is initiated
    }


    public ArrayList<Message> getMessages() {
        return messages;
    }

    public void addMessages(Message m) {
        messages.add(m);
    }


    public String getId() {
        //id = ID.toString();
        return id;

    }
    //Added getter so the controller can fetch the persona (and its prompt)
    public Persona getPersona() {
        return persona;
    }

/*
package uk.accente.commoImperium.conversation;

import uk.accente.commoImperium.Persona;
import java.util.ArrayList;
import java.util.UUID;

public class Conversation {
    // ----------------------------------------------------
    // LOGIC: WHY ARE THESE FIELDS HERE?
    // 1. Every individual conversation needs a unique 'id'
    //    so the web browser can find this specific chat later.
    // 2. We store the 'Persona' inside the conversation because
    //    the chat thread must permanently know WHO it is talking to
    //    (e.g., Morag or Ed) to use the correct AI prompt rules.
    // 3. The 'messages' list acts as the historical memory box
    //    storing the actual chat back-and-forth log.
    // ----------------------------------------------------
    final UUID id;
    Persona personaId;
    ArrayList<Message> messages;

    // Constructor: The assembly line that builds a fresh chat box
    public Conversation(Persona personaId) {
        // Automatically stamps a permanent, random unique ID onto this thread
        this.id = UUID.randomUUID();
        // Locks the chosen character persona to this specific chat session
        this.personaId = personaId;
        // Sets up a completely empty list ready to hold future incoming text messages
        this.messages = new ArrayList<>();
    }

    public ArrayList<Message> getMessages() { return messages; }
    public void addMessages(Message m) { messages.add(m); }
    public UUID getId() { return id; }
}

 */




}
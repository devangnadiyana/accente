package uk.accente.conversation;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.Persona;
import uk.accente.repair.Breakdown;
import uk.accente.repair.BreakdownRepository;

import java.util.List;

/**
 * The one class that reads and writes chats: conversations, their messages and their
 * breakdowns. Because storage sits in one place, nothing else in the app has to know how
 * chats are kept.
 */
@Service//
public class ConversationRecords {

    private final ConversationRepository conversations;
    private final MessageRepository messages;
    private final BreakdownRepository breakdowns;

    public ConversationRecords(ConversationRepository conversations, MessageRepository messages,
                               BreakdownRepository breakdowns) {
        this.conversations = conversations;
        this.messages = messages;
        this.breakdowns = breakdowns;
    }

    /** Starts a new chat with this character and writes it to the database. */
    public Conversation addConversation(Persona persona, String learnerId) {
        return keep(new Conversation(persona.personaId(), learnerId));
    }

    /**
     * Writes a chat to the database. ConversationService uses this for a chat it has built in
     * memory but held back until the character's first reply has arrived.
     */
    public Conversation keep(Conversation c) {
        return conversations.save(c);
    }

    /** A chat that belongs to nobody in particular. Same as above with no learner. */
    public Conversation addConversation(Persona persona) {
        return addConversation(persona, null);
    }

    public Conversation findConvoRecord(String requestedId){
        if (requestedId == null || requestedId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found: no id was given");
        }
        // 404 when there is no such conversation.
        return conversations.findById(requestedId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found: " + requestedId));
    }

    /** Writes one line into a chat. role is "user" or "assistant". */
    public Message addMessage(Conversation c, String role, String text) {
        return messages.save(new Message(c.getId(), role, text));
    }

    /** Every line of the chat, oldest first. */
    public List<Message> messagesOf(Conversation c) {
        return messages.findByConversationIdOrderByIdAsc(c.getId());
    }

    /** The character's most recent line, or null if they have not spoken yet. */
    public String lastAssistantLine(List<Message> history) {
        for (int i = history.size() - 1; i >= 0; i--) {
            Message m = history.get(i);
            if (m.getRole().equals("assistant")) {
                return m.getText();
            }
        }
        return null;
    }

    public Breakdown addBreakdown(Conversation c, String city, String triggerLine, String priorLine,
                                  List<String> featureIds) {
        return breakdowns.save(new Breakdown(c.getId(), city, triggerLine, priorLine, featureIds));
    }

    public List<Breakdown> breakdownsOf(Conversation c) {
        return breakdowns.findByConversationIdOrderByIdAsc(c.getId());
    }

    /** A learner's chats, newest first. */
    public List<Conversation> conversationsOf(String learnerId) {
        return conversations.findByLearnerIdOrderByStartedAtDesc(learnerId);
    }

    public long countConversations() {
        return conversations.count();
    }

    public long countBreakdowns() {
        return breakdowns.count();
    }
}

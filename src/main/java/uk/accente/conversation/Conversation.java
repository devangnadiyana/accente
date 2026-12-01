package uk.accente.conversation;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * One chat thread: a row of the "conversations" table.
 *
 * It holds only what identifies the chat: its id, the persona and the learner. Messages and
 * breakdowns are rows in their own tables that carry this conversation's id.
 */
@Entity
@Table(name = "conversations")
public class Conversation {

    @Id
    private String id;
    private String personaId;
    private String learnerId;  // null when nobody is signed in
    private Instant startedAt;

    /** The database layer needs an empty constructor to build objects from rows. */
    protected Conversation() {
    }

    public Conversation(String personaId, String learnerId) {
        this.id = UUID.randomUUID().toString();
        this.personaId = personaId;
        this.learnerId = learnerId;
        this.startedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getPersonaId() {
        return personaId;
    }

    public String getLearnerId() {
        return learnerId;
    }

    public Instant getStartedAt() {
        return startedAt;
    }
}

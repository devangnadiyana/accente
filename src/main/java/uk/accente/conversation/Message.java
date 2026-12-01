package uk.accente.conversation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * One line of a chat: a row of the "messages" table.
 *
 * role is "user" (the learner) or "assistant" (the character). Those two words are the AI
 * service's own. The character's name never goes here.
 */
@Entity
@Table(name = "messages")
public class Message {

    // The database numbers the rows itself, so sorting by id puts a conversation back in the
    // order it was spoken.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String conversationId;

    // Some databases keep the words "role" and "text" for themselves, so the columns get
    // safer names.
    @Column(name = "speaker_role")
    private String role;

    @Column(name = "content", length = 4000)
    private String text;

    private Instant createdAt;

    protected Message() {
    }

    public Message(String conversationId, String role, String text) {
        this.conversationId = conversationId;
        this.role = role;
        this.text = text;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String getRole() {
        return role;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

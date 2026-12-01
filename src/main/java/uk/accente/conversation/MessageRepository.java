package uk.accente.conversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Reads and writes the "messages" table. Spring writes the code behind this interface. */
public interface MessageRepository extends JpaRepository<Message, Long> {

    // SELECT * FROM messages WHERE conversation_id = ? ORDER BY id ASC   (oldest line first)
    List<Message> findByConversationIdOrderByIdAsc(String conversationId);
}

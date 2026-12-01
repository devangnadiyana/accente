package uk.accente.conversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Reads and writes the "conversations" table. Spring writes the code behind this interface,
 * and it builds the query below from the method's name.
 */
public interface ConversationRepository extends JpaRepository<Conversation, String> {

    List<Conversation> findByLearnerIdOrderByStartedAtDesc(String learnerId);
}

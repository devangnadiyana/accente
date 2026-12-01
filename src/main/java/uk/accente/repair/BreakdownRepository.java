package uk.accente.repair;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Reads and writes the "breakdowns" table. Spring writes the code behind this interface. */
public interface BreakdownRepository extends JpaRepository<Breakdown, Long> {

    List<Breakdown> findByConversationIdOrderByIdAsc(String conversationId);
}

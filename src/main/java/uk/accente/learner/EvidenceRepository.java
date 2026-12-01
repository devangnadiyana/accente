package uk.accente.learner;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Reads and writes the "evidence" table. Spring writes the code behind this interface. */
public interface EvidenceRepository extends JpaRepository<Evidence, Long> {

    // SELECT * FROM evidence WHERE learner_id = ? AND city = ?
    List<Evidence> findByLearnerIdAndCity(String learnerId, String city);
}

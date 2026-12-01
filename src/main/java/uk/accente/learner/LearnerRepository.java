package uk.accente.learner;

import org.springframework.data.jpa.repository.JpaRepository;

/** Reads and writes the "learners" table. Spring writes the code behind this interface. */
public interface LearnerRepository extends JpaRepository<Learner, String> {

    long countByCity(String city);
}

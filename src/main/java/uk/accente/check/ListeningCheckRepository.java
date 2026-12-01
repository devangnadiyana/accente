package uk.accente.check;

import org.springframework.data.jpa.repository.JpaRepository;

/** Reads and writes the "listening_checks" table. Spring writes the code behind this interface. */
public interface ListeningCheckRepository extends JpaRepository<ListeningCheck, String> {

    // SELECT COUNT(*) FROM listening_checks WHERE city = ?
    long countByCity(String city);
}

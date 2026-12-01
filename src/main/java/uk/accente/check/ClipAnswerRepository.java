package uk.accente.check;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Reads and writes the "clip_answers" table. Spring writes the code behind this interface. */
public interface ClipAnswerRepository extends JpaRepository<ClipAnswer, Long> {

    List<ClipAnswer> findByCheckIdOrderByIdAsc(String checkId);

    // SELECT EXISTS(SELECT 1 FROM clip_answers WHERE check_id = ? AND clip_id = ?)
    boolean existsByCheckIdAndClipId(String checkId, String clipId);
}

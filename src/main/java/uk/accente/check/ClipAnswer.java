package uk.accente.check;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * What one person typed for one clip, and the mark it got. One row of the "clip_answers" table.
 */
@Entity
@Table(name = "clip_answers")
public class ClipAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String checkId;
    private String clipId;

    @Column(length = 1000)
    private String typed;

    private int score;

    private Instant createdAt;

    protected ClipAnswer() {
    }

    public ClipAnswer(String checkId, String clipId, String typed, int score) {
        this.checkId = checkId;
        this.clipId = clipId;
        this.typed = typed;
        this.score = score;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCheckId() {
        return checkId;
    }

    public String getClipId() {
        return clipId;
    }

    public String getTyped() {
        return typed;
    }

    public int getScore() {
        return score;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

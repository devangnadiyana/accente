package uk.accente.repair;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * One moment where the learner did not follow the character. One row of the "breakdowns" table.
 *
 * triggerLine  what the learner said        "sorry?"
 * priorLine    the line they could not follow "Ah'm away tae get the messages."
 * featureIds   which Atlas features were in that line, as ids joined by commas: "gla.away,gla.messages"
 *
 * featureIds is the app's guess at why the line was hard. It is what turns a list of
 * "sorry?"s into a plan of what to practise.
 */
@Entity
@Table(name = "breakdowns")
public class Breakdown {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String conversationId;
    private String city;

    @Column(length = 1000)
    private String triggerLine;

    @Column(length = 4000)
    private String priorLine;

    @Column(length = 1000)
    private String featureIds;

    private Instant createdAt;

    protected Breakdown() {
    }

    public Breakdown(String conversationId, String city, String triggerLine, String priorLine, List<String> featureIds) {
        this.conversationId = conversationId;
        this.city = city;
        this.triggerLine = triggerLine;
        this.priorLine = priorLine;
        this.featureIds = String.join(",", featureIds);
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String getCity() {
        return city;
    }

    public String getTriggerLine() {
        return triggerLine;
    }

    public String getPriorLine() {
        return priorLine;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /** "gla.away,gla.messages" -> [gla.away, gla.messages]. An empty column gives an empty list. */
    public List<String> featureIdList() {
        List<String> ids = new ArrayList<>();
        if (featureIds == null || featureIds.isBlank()) {
            return ids;
        }
        for (String id : featureIds.split(",")) {
            ids.add(id.trim());
        }
        return ids;
    }
}

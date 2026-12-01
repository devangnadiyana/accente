package uk.accente.conversation;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.Persona;
import uk.accente.atlas.AtlasFeature;
import uk.accente.atlas.AtlasLoader;
import uk.accente.data.AllOrNothing;
import uk.accente.learner.Evidence;
import uk.accente.learner.LearnerProfile;
import uk.accente.learner.ProfileService;
import uk.accente.persona.PersonaLoader;
import uk.accente.persona.PersonaService;
import uk.accente.repair.Breakdown;
import uk.accente.repair.RepairDetector;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * The rules of a conversation: what happens, in order, when the learner says something.
 *
 * Typed turns (/api/reply) and spoken turns (/api/talk) both end in takeTurn, so the rules of
 * a turn are written in exactly one place.
 */
@Service
public class ConversationService {

    public static final String DEFAULT_PERSONA = "glasgow_morag";
    private static final int LONGEST_LINE = 1000;

    // The AI service expects the learner to speak first. When the character opens the chat,
    // this stage direction stands in for the learner's first line. It is sent to the AI and
    // never saved, so it never shows up in a transcript.
    static final String OPENING_CUE = "(The learner has just arrived and has not spoken yet. Greet them and start the conversation.)";

    private final PersonaService characterFeatures;
    private final ConversationRecords threadDirectory;
    private final PersonaLoader character;
    private final RepairDetector repairD;
    private final AtlasLoader atlas;
    private final ProfileService profiles;
    private final AllOrNothing allOrNothing;

    public ConversationService(PersonaService characterFeatures, ConversationRecords threadDirectory,
                               PersonaLoader character, RepairDetector repairD,
                               AtlasLoader atlas, ProfileService profiles, AllOrNothing allOrNothing) {
        this.characterFeatures = characterFeatures;
        this.threadDirectory = threadDirectory;
        this.character = character;
        this.repairD = repairD;
        this.atlas = atlas;
        this.profiles = profiles;
        this.allOrNothing = allOrNothing;
    }

    /**
     * Starts a chat with the character speaking first, which is how it happens in real life:
     * the taxi driver says "Alreet pet?" before the passenger has said a word.
     *
     * (A chat can also start with the learner: call takeTurn with no conversation id.)
     *
     * @param personaId which character; null means the default one
     * @param learnerId who is talking; may be null
     */
    public Turn open(String personaId, String learnerId) {
        Persona p = character.get(personaId == null || personaId.isBlank() ? DEFAULT_PERSONA : personaId);
        String who = learnerId == null || learnerId.isBlank() ? null : profiles.find(learnerId).getId();
        Conversation c = new Conversation(p.personaId(), who);

        LearnerProfile profile = who == null ? null : profiles.profileOf(who, p.city());
        List<Message> toSend = List.of(new Message(c.getId(), "user", OPENING_CUE));
        String reply = characterFeatures.reply(toSend, characterFeatures.briefFor(p, profile));

        allOrNothing.write(() -> {
            threadDirectory.keep(c);
            threadDirectory.addMessage(c, "assistant", reply);
        });

        // "you" is null: the learner has not said anything yet.
        return new Turn(c.getId(), p.name(), null, reply, false, List.of(), "/api/say?conversation=" + c.getId());
    }

    /**
     * One turn: the learner says something, the character answers.
     *
     * @param conversationId the chat to continue, or null to start a new one
     * @param personaId      which character, used only when starting a new chat
     * @param learnerId      who is talking, used only when starting a new chat; may be null
     * @param text           what the learner said
     */
    public Turn takeTurn(String conversationId, String personaId, String learnerId, String text) {
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Say something first: 'text' is empty.");
        }
        if (text.length() > LONGEST_LINE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "That is too long for one turn. Keep it under " + LONGEST_LINE + " characters.");
        }

        // 1. Find the chat, or get a new one ready. A new chat is only held in memory here.
        //    It is written to the database in step 5, with the rest of the turn.
        boolean starting = conversationId == null || conversationId.isBlank();
        Conversation c;
        if (starting) {
            Persona chosen = character.get(personaId == null || personaId.isBlank() ? DEFAULT_PERSONA : personaId);
            // An unknown learner id fails here with a 404, before anything is saved.
            String who = learnerId == null || learnerId.isBlank() ? null : profiles.find(learnerId).getId();
            c = new Conversation(chosen.personaId(), who);
        } else {
            c = threadDirectory.findConvoRecord(conversationId);
        }
        Persona p = character.get(c.getPersonaId());
        String city = p.city();
        String learner = c.getLearnerId();  // a chat keeps the learner it started with

        // 2. What was the learner replying to?
        List<Message> history = threadDirectory.messagesOf(c);
        String prior = threadDirectory.lastAssistantLine(history);

        // 3. Did they follow it? A "sorry?" only counts if the character has already spoken.
        boolean askedForRepeat = prior != null && repairD.isRepair(text);
        List<AtlasFeature> inPriorLine = prior == null ? List.of() : atlas.featuresIn(city, prior);

        // 4. Ask the character. Nothing has been saved yet, so if the AI call fails,
        //    no half-finished turn is left behind in the database.
        LearnerProfile profile = learner == null ? null : profiles.profileOf(learner, city);
        List<Message> toSend = new ArrayList<>();
        if (!history.isEmpty() && history.get(0).getRole().equals("assistant")) {
            // The character opened this chat (see open above). Put the stage direction back at
            // the front, so that what the AI is sent still begins with the learner's side.
            toSend.add(new Message(c.getId(), "user", OPENING_CUE));
        }
        // The model is sent the whole conversation, not only the newest line.
        toSend.addAll(history);
        toSend.add(new Message(c.getId(), "user", text));
        String reply = characterFeatures.reply(toSend, characterFeatures.briefFor(p, profile));

        // 5. Write the turn down: every row of it, or none of it (see AllOrNothing).
        allOrNothing.write(() -> {
            if (starting) {
                threadDirectory.keep(c);
            }
            threadDirectory.addMessage(c, "user", text);
            if (askedForRepeat) {
                threadDirectory.addBreakdown(c, city, text, prior, ids(inPriorLine));
            }
            if (learner != null && prior != null) {
                // One line in the ledger per feature that was in the line they were answering.
                profiles.record(learner, city, inPriorLine,
                        askedForRepeat ? Evidence.Kind.MISSED_IN_TALK : Evidence.Kind.PASSED_IN_TALK);
                profiles.noteTurn(learner, askedForRepeat);
            }
            threadDirectory.addMessage(c, "assistant", reply);
        });

        // 6. Answer.
        return new Turn(c.getId(), p.name(), text, reply, askedForRepeat,
                askedForRepeat ? names(inPriorLine) : List.of(),
                "/api/say?conversation=" + c.getId());
    }

    // ------------------------------------------------------------------------------------------
    // Reading a chat back
    // ------------------------------------------------------------------------------------------

    /** One line of a transcript, as the screen needs it. */
    public record Line(String role, String text, Instant at) {
    }

    public record Transcript(String conversationId, String persona, String speaker, String city, List<Line> lines) {
    }

    public Transcript transcriptOf(String conversationId) {
        Conversation c = threadDirectory.findConvoRecord(conversationId);
        Persona p = character.get(c.getPersonaId());
        List<Line> lines = new ArrayList<>();
        for (Message m : threadDirectory.messagesOf(c)) {
            lines.add(new Line(m.getRole(), m.getText(), m.getCreatedAt()));
        }
        return new Transcript(c.getId(), p.personaId(), p.name(), p.city(), lines);
    }

    /** One moment the learner did not follow, with the Atlas's explanation of why. */
    public record Missed(String youSaid, String line, String plain, List<AtlasFeature> features, Instant at) {
    }

    /** The breakdowns of one chat, without the plain-English versions (no AI call, so it is instant). */
    public List<Missed> breakdownsOf(String conversationId) {
        Conversation c = threadDirectory.findConvoRecord(conversationId);
        List<Missed> missed = new ArrayList<>();
        for (Breakdown b : threadDirectory.breakdownsOf(c)) {
            missed.add(new Missed(b.getTriggerLine(), b.getPriorLine(), "", atlas.findAll(b.featureIdList()), b.getCreatedAt()));
        }
        return missed;
    }

    public record Summary(String conversationId, String speaker, String city, int yourTurns, int repeatsAskedFor,
                          List<Missed> missed, LearnerProfile profile) {
    }

    /**
     * The end-of-chat page: how it went, what was missed and why, and what to practise next.
     * Everything comes from the database and the Atlas except the plain-English versions of the
     * missed lines, which cost one AI call. If that call fails they are simply left blank.
     */
    public Summary summaryOf(String conversationId) {
        Conversation c = threadDirectory.findConvoRecord(conversationId);
        Persona p = character.get(c.getPersonaId());

        int yourTurns = 0;
        for (Message m : threadDirectory.messagesOf(c)) {
            if (m.getRole().equals("user")) {
                yourTurns++;
            }
        }

        List<Breakdown> breakdowns = threadDirectory.breakdownsOf(c);
        List<String> lines = new ArrayList<>();
        for (Breakdown b : breakdowns) {
            lines.add(b.getPriorLine());
        }
        List<String> plain = characterFeatures.plainEnglish(lines);

        List<Missed> missed = new ArrayList<>();
        for (int i = 0; i < breakdowns.size(); i++) {
            Breakdown b = breakdowns.get(i);
            missed.add(new Missed(b.getTriggerLine(), b.getPriorLine(), plain.get(i),
                    atlas.findAll(b.featureIdList()), b.getCreatedAt()));
        }

        LearnerProfile profile = c.getLearnerId() == null ? null : profiles.profileOf(c.getLearnerId(), p.city());
        return new Summary(c.getId(), p.name(), p.city(), yourTurns, breakdowns.size(), missed, profile);
    }

    private static List<String> ids(List<AtlasFeature> features) {
        List<String> ids = new ArrayList<>();
        for (AtlasFeature feature : features) {
            ids.add(feature.id());
        }
        return ids;
    }

    private static List<String> names(List<AtlasFeature> features) {
        List<String> names = new ArrayList<>();
        for (AtlasFeature feature : features) {
            names.add(feature.name());
        }
        return names;
    }
}

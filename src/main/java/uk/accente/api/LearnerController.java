package uk.accente.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.accente.Persona;
import uk.accente.conversation.Conversation;
import uk.accente.conversation.ConversationRecords;
import uk.accente.learner.Difficulty;
import uk.accente.learner.Learner;
import uk.accente.learner.LearnerProfile;
import uk.accente.learner.ProfileService;
import uk.accente.persona.PersonaLoader;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * The endpoints for learners.
 *
 *   POST /api/learners                 { "name": "Asha", "city": "newcastle", "firstLanguage": "Hindi" }
 *   GET  /api/learners/{id}            the learner's own details
 *   GET  /api/learners/{id}/profile    weak spots, what comes next, and the full course map
 *   GET  /api/learners/{id}/conversations   their past chats, newest first
 *
 * Signing up returns an id. The browser stores it and sends it with later requests. That id
 * is the only "login" in version 1.
 */
@RestController
public class LearnerController {

    private final ProfileService profiles;
    private final ConversationRecords threadDirectory;
    private final PersonaLoader character;

    public LearnerController(ProfileService profiles, ConversationRecords threadDirectory, PersonaLoader character) {
        this.profiles = profiles;
        this.threadDirectory = threadDirectory;
        this.character = character;
    }

    public record NewLearner(String name, String city, String firstLanguage) {
    }

    /**
     * What the API sends back about a learner. It is built field by field instead of returning
     * the Learner object itself, so a column added to the table later can't leak out by accident.
     */
    public record LearnerView(String id, String name, String city, String firstLanguage,
                              Difficulty difficulty, Instant joined) {
    }

    @PostMapping("/api/learners")
    public LearnerView register(@RequestBody NewLearner request) {
        return view(profiles.register(request.name(), request.city(), request.firstLanguage()));
    }

    @GetMapping("/api/learners/{id}")
    public LearnerView learner(@PathVariable String id) {
        return view(profiles.find(id));
    }

    // city is optional: without it, the profile is for the city the learner signed up for.
    @GetMapping("/api/learners/{id}/profile")
    public LearnerProfile profile(@PathVariable String id, @RequestParam(required = false) String city) {
        return profiles.profileOf(id, city);
    }

    /** One past chat, as a line in the learner's history. The lines themselves are at /api/conversations/{id}. */
    public record ChatView(String conversationId, String persona, String speaker, String city, Instant startedAt) {
    }

    @GetMapping("/api/learners/{id}/conversations")
    public List<ChatView> conversations(@PathVariable String id) {
        profiles.find(id);// an unknown learner is a 404, not an empty list
        List<ChatView> chats = new ArrayList<>();
        for (Conversation c : threadDirectory.conversationsOf(id)) {
            Persona p = character.get(c.getPersonaId());
            chats.add(new ChatView(c.getId(), p.personaId(), p.name(), p.city(), c.getStartedAt()));
        }
        return chats;
    }

    private static LearnerView view(Learner learner) {
        return new LearnerView(learner.getId(), learner.getName(), learner.getCity(),
                learner.getFirstLanguage(), learner.getDifficulty(), learner.getCreatedAt());
    }
}

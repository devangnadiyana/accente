package uk.accente.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.accente.conversation.ConversationService;
import uk.accente.conversation.Turn;

import java.util.List;

/**
 * The endpoints for typed conversation.
 *
 * This class only takes the values out of the request and passes them on. The rules of a
 * turn live in ConversationService, and the voice endpoints use the same ones.
 */
@RestController
public class ReplyController {

    private final ConversationService flow;

    public ReplyController(ConversationService flow) {
        this.flow = flow;
    }

    // The GET version, handy for trying the API from the address bar.
    @GetMapping("/api/reply")
    public Turn reply(@RequestParam(required = false) String conversation,
                      @RequestParam(required = false) String persona,
                      @RequestParam(required = false) String learner,
                      @RequestParam String text) {
        return flow.takeTurn(conversation, persona, learner, text);
    }

    /**
     * JSON body of POST /api/reply:
     *   { "conversation": "...", "persona": "newcastle_johnny", "learner": "...", "text": "hello" }
     * Fields left out arrive as null.
     */
    public record ReplyRequest(String conversation, String persona, String learner, String text) {
    }

    // The front end uses POST: the request changes things and costs money, and it keeps what
    // the learner said out of the address bar and the logs.
    @PostMapping("/api/reply")
    public Turn replyFromBody(@RequestBody ReplyRequest request) {
        return flow.takeTurn(request.conversation(), request.persona(), request.learner(), request.text());
    }

    /** What to send to start a chat with the character speaking first. Both fields are optional. */
    public record StartRequest(String persona, String learner) {
    }

    // POST /api/conversations  { "persona": "newcastle_johnny", "learner": "..." }
    // The character speaks first. The answer is a Turn like any other, with "you" empty.
    @PostMapping("/api/conversations")
    public Turn start(@RequestBody StartRequest request) {
        return flow.open(request.persona(), request.learner());
    }

    /** Every moment in a chat where the learner asked for a repeat, with the Atlas's reason. */
    @GetMapping("/api/breakdowns")
    public List<ConversationService.Missed> breakdownList(@RequestParam String conversation) {
        return flow.breakdownsOf(conversation);
    }

    @GetMapping("/api/conversations/{id}")
    public ConversationService.Transcript transcript(@PathVariable String id) {
        return flow.transcriptOf(id);
    }

    /** The end-of-chat page. */
    @GetMapping("/api/conversations/{id}/summary")
    public ConversationService.Summary summary(@PathVariable String id) {
        return flow.summaryOf(id);
    }
}

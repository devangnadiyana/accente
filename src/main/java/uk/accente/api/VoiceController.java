package uk.accente.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.conversation.Conversation;
import uk.accente.conversation.ConversationRecords;
import uk.accente.conversation.ConversationService;
import uk.accente.conversation.Turn;
import uk.accente.learner.ProfileService;
import uk.accente.voice.Audio;
import uk.accente.voice.Speech;

import java.io.IOException;
import java.util.Map;

/**
 * The endpoints for voice.
 *
 *   GET  /api/say         text in, sound out
 *   POST /api/transcribe  recording in, words out
 *   POST /api/talk        recording in, a full turn out: what was heard, and the reply
 *
 * A spoken turn from the browser is two requests: POST the recording to /api/talk, then play
 * the audioUrl that comes back.
 */
@RestController
public class VoiceController {

    private final Speech speech;
    private final ConversationService flow;
    private final ConversationRecords threadDirectory;
    private final ProfileService profiles;

    public VoiceController(Speech speech, ConversationService flow, ConversationRecords threadDirectory,
                           ProfileService profiles) {
        this.speech = speech;
        this.flow = flow;
        this.threadDirectory = threadDirectory;
        this.profiles = profiles;
    }

    /**
     * Text to speech. Two ways to use it:
     *   /api/say?conversation=ID           the character's latest line in that chat,
     *                                      at the speed that suits the learner
     *   /api/say?text=Bed three, pal       any line; handy for a quick test
     * Add &speed=0.8 to either for a slower replay.
     *
     * It returns the sound itself with a label saying what kind of sound it is, so the
     * browser plays it instead of downloading it.
     */
    @GetMapping("/api/say")
    public ResponseEntity<byte[]> say(@RequestParam(required = false) String text,
                                      @RequestParam(required = false) String conversation,
                                      @RequestParam(defaultValue = ConversationService.DEFAULT_PERSONA) String persona,
                                      @RequestParam(required = false) Double speed) {
        String line = text;
        String personaId = persona;
        double pace = speed == null ? 1.0 : speed;

        if (conversation != null && !conversation.isBlank()) {
            Conversation c = threadDirectory.findConvoRecord(conversation);
            line = threadDirectory.lastAssistantLine(threadDirectory.messagesOf(c));
            if (line == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nobody has spoken in that conversation yet.");
            }
            personaId = c.getPersonaId();
            if (speed == null && c.getLearnerId() != null) {
                pace = profiles.find(c.getLearnerId()).getDifficulty().speed();
            }
        }

        Audio audio = speech.say(line, personaId, pace);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(audio.contentType()))
                .body(audio.bytes());
    }

    /** Speech to text. The recording arrives as an uploaded file, in a form field called "audio". */
    @PostMapping("/api/transcribe")
    public Map<String, String> transcribe(@RequestParam("audio") MultipartFile audio) throws IOException {
        return Map.of("text", speech.hear(audio.getBytes(), audio.getContentType()));
    }

    /** A spoken turn: the recording is turned into words, then treated exactly like a typed line. */
    @PostMapping("/api/talk")
    public Turn talk(@RequestParam("audio") MultipartFile audio,
                     @RequestParam(required = false) String conversation,
                     @RequestParam(required = false) String persona,
                     @RequestParam(required = false) String learner) throws IOException {
        String heard = speech.hear(audio.getBytes(), audio.getContentType());
        if (heard.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "I could not make out any words. Try again, a little closer to the microphone.");
        }
        return flow.takeTurn(conversation, persona, learner, heard);
    }
}

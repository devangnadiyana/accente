package uk.accente.api;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.Persona;
import uk.accente.check.CheckService;
import uk.accente.check.Clip;
import uk.accente.check.ClipLoader;
import uk.accente.conversation.ConversationService;
import uk.accente.persona.PersonaLoader;
import uk.accente.voice.Audio;
import uk.accente.voice.Speech;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The endpoints for the listening check.
 *
 *   POST /api/check/start                   { "city": "newcastle", "learner": "..." }  -> the clips to play
 *   GET  /api/check/clips/{clipId}/audio    the sound of one clip
 *   POST /api/check/{checkId}/answer        { "clip": "ncl-03", "typed": "are you going to town tonight" }
 *   GET  /api/check/{checkId}               the result so far
 */
@RestController
public class CheckController {

    private final CheckService checks;
    private final ClipLoader clips;
    private final PersonaLoader character;
    private final Speech speech;
    // Stand-in audio already made, by clip id. A clip's sentence never changes, so the voice
    // only has to be paid for the first time each clip is played.
    private final Map<String, Audio> standIns = new ConcurrentHashMap<>();

    public CheckController(CheckService checks, ClipLoader clips, PersonaLoader character, Speech speech) {
        this.checks = checks;
        this.clips = clips;
        this.character = character;
        this.speech = speech;
    }

    public record StartRequest(String city, String learner) {
    }

    @PostMapping("/api/check/start")
    public CheckService.Started start(@RequestBody StartRequest request) {
        return checks.start(request.learner(), request.city());
    }

    public record AnswerRequest(String clip, String typed) {
    }

    @PostMapping("/api/check/{checkId}/answer")
    public CheckService.Marked answer(@PathVariable String checkId, @RequestBody AnswerRequest request) {
        return checks.answer(checkId, request.clip(), request.typed());
    }

    @GetMapping("/api/check/{checkId}")
    public CheckService.Result result(@PathVariable String checkId) {
        return checks.resultOf(checkId);
    }

    /**
     * The sound of one clip.
     *
     * If a real recording has been saved in src/main/resources/recordings/<city>/<id>.mp3, that is what plays.
     * If not, the sentence is read out by the stand-in voice, and the reply carries the header
     * X-Accente-Placeholder: true so the screen can say "practice voice". That lets the whole
     * check be built and demonstrated before the local speakers have been recorded.
     */
    @GetMapping("/api/check/clips/{clipId}/audio")
    public ResponseEntity<byte[]> audio(@PathVariable String clipId) throws IOException {
        Clip clip = clips.find(clipId);
        if (clip == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such clip: " + clipId);
        }

        if (clips.hasRecording(clip)) {
            try (var in = new ClassPathResource(clip.recordingPath()).getInputStream()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType("audio/mpeg"))
                        .body(in.readAllBytes());
            }
        }

        Audio standIn = standIns.get(clipId);
        if (standIn == null) {
            Persona local = character.firstFrom(clip.city());
            String personaId = local == null ? ConversationService.DEFAULT_PERSONA : local.personaId();
            standIn = speech.say(clip.said(), personaId, 1.0);
            standIns.put(clipId, standIn);
        }
        return ResponseEntity.ok()
                .header("X-Accente-Placeholder", "true")
                .contentType(MediaType.parseMediaType(standIn.contentType()))
                .body(standIn.bytes());
    }
}

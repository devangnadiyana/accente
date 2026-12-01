package uk.accente.voice;

import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * The one place the rest of the app goes to for hearing and speaking.
 *
 * Voice and Transcriber are the raw providers. This class adds the app's own rules around them:
 * which voice a character gets, how slow or fast is allowed, how long a line may be.
 * Keeping the rules here means they hold whichever provider is plugged in.
 */
@Service
public class Speech {

    public static final double SLOWEST = 0.7;
    public static final double FASTEST = 1.2;
    private static final int LONGEST_LINE = 600;

    private final Voice voice;
    private final Transcriber ear;
    private final Environment settings;

    // Environment is Spring's view of application.properties and the environment variables.
    // It is used here, instead of @Value, because the setting's NAME is only known when a
    // request arrives: "elevenlabs.voice." + whichever character is speaking.
    public Speech(Voice voice, Transcriber ear, Environment settings) {
        this.voice = voice;
        this.ear = ear;
        this.settings = settings;
    }

    /** Speaks a line in a character's voice. */
    public Audio say(String text, String personaId, double speed) {
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "There is nothing to say: the text is empty.");
        }
        if (text.length() > LONGEST_LINE) {
            // Every character of speech costs money, so one request cannot ask for an essay.
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "That is too long to speak in one go. Keep it under " + LONGEST_LINE + " characters.");
        }
        double pace = Math.max(SLOWEST, Math.min(FASTEST, speed));
        return voice.say(text, voiceFor(personaId), pace);
    }

    /** Turns a recording into words. */
    public String hear(byte[] audio, String contentType) {
        if (audio == null || audio.length == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The recording is empty.");
        }
        return ear.transcribe(audio, contentType);
    }

    /** The character's own voice if one is set, otherwise the default voice. */
    String voiceFor(String personaId) {
        String own = settings.getProperty("elevenlabs.voice." + personaId, "");
        if (!own.isBlank()) {
            return own;
        }
        return settings.getProperty("elevenlabs.voice.default", "");
    }
}

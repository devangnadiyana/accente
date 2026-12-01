package uk.accente.voice;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Speech's own rules (which voice, how fast, how long), tested with a stand-in voice that only
 * writes down what it was asked for.
 */
class SpeechTest {

    private final List<String> asked = new ArrayList<>();

    private final Voice recorder = (text, voiceId, speed) -> {
        asked.add(voiceId + " at " + speed);
        return new Audio(new byte[0], "audio/wav");
    };

    private final Transcriber ear = new ScriptedTranscriber();

    private final MockEnvironment settings = new MockEnvironment()
            .withProperty("elevenlabs.voice.default", "stock-voice")
            .withProperty("elevenlabs.voice.newcastle_johnny", "johnnys-voice")
            .withProperty("elevenlabs.voice.glasgow_morag", "");

    private final Speech speech = new Speech(recorder, ear, settings);

    @Test
    void aCharacterWithItsOwnVoiceUsesItAndTheOthersGetTheDefault() {
        speech.say("Alreet?", "newcastle_johnny", 1.0);
        speech.say("Awright?", "glasgow_morag", 1.0);      // set, but empty
        speech.say("Hello.", "london_terry", 1.0);          // not set at all

        assertEquals(List.of("johnnys-voice at 1.0", "stock-voice at 1.0", "stock-voice at 1.0"), asked);
    }

    @Test
    void theSpeedIsKeptWithinWhatTheVoiceAllows() {
        speech.say("Alreet?", "newcastle_johnny", 0.2);
        speech.say("Alreet?", "newcastle_johnny", 3.0);
        speech.say("Alreet?", "newcastle_johnny", 0.85);

        assertEquals(List.of("johnnys-voice at 0.7", "johnnys-voice at 1.2", "johnnys-voice at 0.85"), asked);
    }

    @Test
    void anEmptyLineOrAnEssayIsRefusedBeforeAnyMoneyIsSpent() {
        assertThrows(ResponseStatusException.class, () -> speech.say("", "newcastle_johnny", 1.0));
        assertThrows(ResponseStatusException.class, () -> speech.say(null, "newcastle_johnny", 1.0));
        assertThrows(ResponseStatusException.class, () -> speech.say("x".repeat(601), "newcastle_johnny", 1.0));

        assertEquals(List.of(), asked);   // the voice was never called
    }

    @Test
    void anEmptyRecordingIsRefusedAndARealOneIsHeard() {
        assertThrows(ResponseStatusException.class, () -> speech.hear(new byte[0], "audio/webm"));
        assertThrows(ResponseStatusException.class, () -> speech.hear(null, "audio/webm"));

        assertEquals("Okay, thank you.", speech.hear(new byte[2], "audio/webm"));
    }
}

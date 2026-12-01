package uk.accente.voice;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.PretendServer;
import uk.accente.config.Budget;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** ElevenLabsVoice tested against a stand-in ElevenLabs running on this machine. */
class ElevenLabsVoiceTest {

    private PretendServer elevenLabs;

    // Stands in for an MP3. Our code must hand these bytes on without changing one of them.
    private static final byte[] SOUND = {73, 68, 51, 4, 0, 0, 0, 0, 0, 21, -1, -5};

    @BeforeEach
    void start() throws IOException {
        elevenLabs = new PretendServer();
    }

    @AfterEach
    void stop() {
        elevenLabs.close();
    }

    private ElevenLabsVoice voice(String apiKey) {
        return new ElevenLabsVoice(RestClient.create(), elevenLabs.url(), apiKey, "eleven_multilingual_v2", new Budget(0));
    }

    @Test
    void itSendsTheLineAndReturnsTheSoundUntouched() {
        elevenLabs.willAnswer(200, "audio/mpeg", SOUND);

        Audio audio = voice("test-key").say("Alreet pet?", "voice-123", 0.85);

        assertEquals("audio/mpeg", audio.contentType());
        assertArrayEquals(SOUND, audio.bytes());

        assertEquals("POST", elevenLabs.method());
        assertEquals("/v1/text-to-speech/voice-123", elevenLabs.path());
        assertEquals("output_format=mp3_44100_128", elevenLabs.query());
        assertEquals("test-key", elevenLabs.header("xi-api-key"));
        assertTrue(elevenLabs.header("Content-Type").startsWith("application/json"));

        String sent = elevenLabs.bodyAsText();
        assertTrue(sent.contains("\"text\":\"Alreet pet?\""), sent);
        assertTrue(sent.contains("\"model_id\":\"eleven_multilingual_v2\""), sent);
        assertTrue(sent.contains("\"voice_settings\":{\"speed\":0.85}"), sent);
    }

    @Test
    void withNoKeyOrNoVoiceItSaysSoAndCallsNobody() {
        ResponseStatusException noKey = assertThrows(ResponseStatusException.class,
                () -> voice("").say("Alreet pet?", "voice-123", 1.0));
        ResponseStatusException noVoice = assertThrows(ResponseStatusException.class,
                () -> voice("test-key").say("Alreet pet?", "", 1.0));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, noKey.getStatusCode());
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, noVoice.getStatusCode());
        assertEquals(0, elevenLabs.calls());
    }

    @Test
    void anErrorFromElevenLabsBecomesA502ThatQuotesIt() {
        elevenLabs.willAnswer(401, "application/json", """
                {"detail":{"status":"quota_exceeded","message":"This request exceeds your quota."}}""");

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> voice("test-key").say("Alreet pet?", "voice-123", 1.0));

        assertEquals(HttpStatus.BAD_GATEWAY, thrown.getStatusCode());
        assertTrue(thrown.getReason().contains("401"), thrown.getReason());
        assertTrue(thrown.getReason().contains("exceeds your quota"), thrown.getReason());
    }
}

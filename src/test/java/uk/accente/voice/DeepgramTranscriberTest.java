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

/** DeepgramTranscriber tested against a stand-in Deepgram running on this machine. */
class DeepgramTranscriberTest {

    private PretendServer deepgram;

    private static final byte[] RECORDING = {1, 2, 3, 4, 5};

    private static final String HEARD = """
            {"results":{"channels":[{"alternatives":[{"transcript":" Sorry, could you say that again? ","confidence":0.98}]}]}}""";

    @BeforeEach
    void start() throws IOException {
        deepgram = new PretendServer();
    }

    @AfterEach
    void stop() {
        deepgram.close();
    }

    private DeepgramTranscriber ear(String apiKey) {
        return new DeepgramTranscriber(RestClient.create(), deepgram.url(), apiKey, "nova-3", "en", new Budget(0));
    }

    @Test
    void itSendsTheRecordingAsItIsAndReturnsTheWords() {
        deepgram.willAnswer(200, "application/json", HEARD);

        String words = ear("test-key").transcribe(RECORDING, "audio/webm");

        assertEquals("Sorry, could you say that again?", words);

        assertEquals("POST", deepgram.method());
        assertEquals("/v1/listen", deepgram.path());
        assertTrue(deepgram.query().contains("model=nova-3"), deepgram.query());
        assertTrue(deepgram.query().contains("language=en"), deepgram.query());
        assertTrue(deepgram.query().contains("smart_format=true"), deepgram.query());
        assertEquals("Token test-key", deepgram.header("Authorization"));
        assertTrue(deepgram.header("Content-Type").startsWith("audio/webm"), deepgram.header("Content-Type"));
        assertArrayEquals(RECORDING, deepgram.body());   // the same five bytes, untouched
    }

    @Test
    void aRecordingWithNoLabelOrASillyLabelIsSentAsPlainBytes() {
        deepgram.willAnswer(200, "application/json", HEARD);

        ear("test-key").transcribe(RECORDING, null);
        assertTrue(deepgram.header("Content-Type").startsWith("application/octet-stream"), deepgram.header("Content-Type"));

        ear("test-key").transcribe(RECORDING, "not a label");
        assertTrue(deepgram.header("Content-Type").startsWith("application/octet-stream"), deepgram.header("Content-Type"));
    }

    @Test
    void silenceOrAnAnswerOfAnUnexpectedShapeIsHeardAsNothing() {
        deepgram.willAnswer(200, "application/json", """
                {"results":{"channels":[{"alternatives":[{"transcript":""}]}]}}""");
        assertEquals("", ear("test-key").transcribe(RECORDING, "audio/webm"));

        deepgram.willAnswer(200, "application/json", """
                {"results":{"channels":[]}}""");
        assertEquals("", ear("test-key").transcribe(RECORDING, "audio/webm"));

        deepgram.willAnswer(200, "application/json", """
                {"something":"else"}""");
        assertEquals("", ear("test-key").transcribe(RECORDING, "audio/webm"));
    }

    @Test
    void withNoKeyItSaysSoAndCallsNobody() {
        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> ear(" ").transcribe(RECORDING, "audio/webm"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, thrown.getStatusCode());
        assertEquals(0, deepgram.calls());
    }

    @Test
    void anErrorFromDeepgramBecomesA502ThatQuotesIt() {
        deepgram.willAnswer(402, "application/json", """
                {"err_code":"ASR_PAYMENT_REQUIRED","err_msg":"Project does not have enough credits"}""");

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> ear("test-key").transcribe(RECORDING, "audio/webm"));

        assertEquals(HttpStatus.BAD_GATEWAY, thrown.getStatusCode());
        assertTrue(thrown.getReason().contains("402"), thrown.getReason());
        assertTrue(thrown.getReason().contains("enough credits"), thrown.getReason());
    }
}

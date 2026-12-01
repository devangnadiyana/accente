package uk.accente.llm;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.PretendServer;
import uk.accente.config.Budget;
import uk.accente.conversation.Message;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AnthropicChat tested against a stand-in Anthropic running on this machine.
 *
 * The real class, a real HTTP request, a real JSON reply. The only thing that is not real is
 * who answers. That lets these tests check two things no key is needed for: that we send
 * Anthropic exactly what its documentation asks for, and that we cope with every kind of answer.
 */
class AnthropicChatTest {

    private PretendServer anthropic;

    private static final List<Message> HELLO = List.of(new Message("c", "user", "Hello"));

    @BeforeEach
    void start() throws IOException {
        anthropic = new PretendServer();
    }

    @AfterEach
    void stop() {
        anthropic.close();
    }

    private AnthropicChat chat(String apiKey, int callsPerDay) {
        return new AnthropicChat(RestClient.create(), anthropic.url(), apiKey, "test-model", new Budget(callsPerDay));
    }

    @Test
    void itSendsWhatAnthropicAsksForAndReturnsTheWords() {
        anthropic.willAnswer(200, "application/json", """
                {"type":"message","role":"assistant","stop_reason":"end_turn",
                 "content":[{"type":"text","text":"  Alreet pet?  "}]}""");

        String reply = chat("test-key", 0).complete("You are Johnny.", List.of(
                new Message("c", "user", "Hello"),
                new Message("c", "assistant", "Alreet?"),
                new Message("c", "user", "Sorry?")), 300);

        assertEquals("Alreet pet?", reply);   // the spaces round the edge are stripped

        assertEquals(1, anthropic.calls());
        assertEquals("POST", anthropic.method());
        assertEquals("/v1/messages", anthropic.path());
        assertEquals("test-key", anthropic.header("x-api-key"));
        assertEquals("2023-06-01", anthropic.header("anthropic-version"));
        assertTrue(anthropic.header("Content-Type").startsWith("application/json"));

        String sent = anthropic.bodyAsText();
        assertTrue(sent.contains("\"model\":\"test-model\""), sent);
        assertTrue(sent.contains("\"max_tokens\":300"), sent);
        assertTrue(sent.contains("\"system\":\"You are Johnny.\""), sent);
        assertTrue(sent.contains("\"thinking\":{\"type\":\"disabled\"}"), sent);
        // all three lines of the chat went, each with its role
        assertTrue(sent.contains("\"content\":\"Hello\""), sent);
        assertTrue(sent.contains("\"content\":\"Alreet?\""), sent);
        assertTrue(sent.contains("\"content\":\"Sorry?\""), sent);
        assertTrue(sent.contains("\"role\":\"assistant\""), sent);
    }

    @Test
    void theWordsAreFoundEvenWhenAnotherKindOfBlockComesFirst() {
        // Current Claude models can put a "thinking" block ahead of the text.
        anthropic.willAnswer(200, "application/json", """
                {"stop_reason":"end_turn",
                 "content":[{"type":"thinking","thinking":"","signature":"abc"},
                            {"type":"text","text":"Why aye."}]}""");

        assertEquals("Why aye.", chat("test-key", 0).complete("You are Johnny.", HELLO, 300));
    }

    @Test
    void withNoKeyItSaysSoAndCallsNobody() {
        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> chat("", 0).complete("You are Johnny.", HELLO, 300));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, thrown.getStatusCode());
        assertEquals(0, anthropic.calls());
    }

    @Test
    void anErrorFromAnthropicBecomesA502ThatQuotesIt() {
        anthropic.willAnswer(401, "application/json", """
                {"type":"error","error":{"type":"authentication_error","message":"invalid x-api-key"}}""");

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> chat("wrong-key", 0).complete("You are Johnny.", HELLO, 300));

        assertEquals(HttpStatus.BAD_GATEWAY, thrown.getStatusCode());
        assertTrue(thrown.getReason().contains("401"), thrown.getReason());
        assertTrue(thrown.getReason().contains("invalid x-api-key"), thrown.getReason());
    }

    @Test
    void aRefusalBecomesA400() {
        anthropic.willAnswer(200, "application/json", """
                {"stop_reason":"refusal","content":[]}""");

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> chat("test-key", 0).complete("You are Johnny.", HELLO, 300));

        assertEquals(HttpStatus.BAD_REQUEST, thrown.getStatusCode());
    }

    @Test
    void anAnswerWithNoWordsBecomesA502() {
        anthropic.willAnswer(200, "application/json", """
                {"stop_reason":"max_tokens","content":[{"type":"thinking","thinking":"","signature":"abc"}]}""");

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> chat("test-key", 0).complete("You are Johnny.", HELLO, 300));

        assertEquals(HttpStatus.BAD_GATEWAY, thrown.getStatusCode());
    }

    @Test
    void whenAnthropicCannotBeReachedItIsA502() {
        anthropic.close();   // nobody is listening on that address any more

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> chat("test-key", 0).complete("You are Johnny.", HELLO, 300));

        assertEquals(HttpStatus.BAD_GATEWAY, thrown.getStatusCode());
    }

    @Test
    void onceTheDaysBudgetIsSpentNoFurtherCallIsMade() {
        anthropic.willAnswer(200, "application/json", """
                {"stop_reason":"end_turn","content":[{"type":"text","text":"Aye."}]}""");
        AnthropicChat chat = chat("test-key", 1);   // one paid call a day

        assertEquals("Aye.", chat.complete("You are Johnny.", HELLO, 300));
        ResponseStatusException thrown = assertThrows(ResponseStatusException.class,
                () -> chat.complete("You are Johnny.", HELLO, 300));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, thrown.getStatusCode());
        assertEquals(1, anthropic.calls());
    }
}

package uk.accente.llm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.config.Budget;
import uk.accente.conversation.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The real ChatModel: sends the conversation to Anthropic and returns the reply.
 *
 * Thinking is switched off, because one short spoken line doesn't need it and every second of
 * delay is heard. The reply is read from the blocks whose type is "text". A missing key gives
 * a 503, an error from Anthropic a 502, and a refusal a 400. The address is a setting, so a
 * test can point this class at a server on the same machine.
 *
 * https://platform.claude.com/docs/en/models/haiku-5-5/migration-guide
 */
public class AnthropicChat implements ChatModel {

    // Log lines are for whoever runs the app, never for the learner.
    private static final Logger log = LoggerFactory.getLogger(AnthropicChat.class);

    private final RestClient http;
    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final Budget budget;

    public AnthropicChat(RestClient http, String baseUrl, String apiKey, String model, Budget budget) {
        this.http = http;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.budget = budget;
    }

    @Override
    @SuppressWarnings("unchecked")
    public String complete(String system, List<Message> history, int maxTokens) {
        if (apiKey == null || apiKey.isBlank()) {
            // 503 = not available right now. Clearer than letting Anthropic answer with a 401
            // that looks like a bug in this app.
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No Anthropic key. Set the ANTHROPIC_API_KEY environment variable, or run with ACCENTE_OFFLINE=true.");
        }

        List<Map<String, String>> messages = new ArrayList<>();
        for (Message message : history) {
            messages.add(Map.of("role", message.getRole(), "content", message.getText()));
        }
        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "system", system,
                "messages", messages,
                // Thinking is off: one spoken line doesn't need it, and every second of delay is heard.
                "thinking", Map.of("type", "disabled")
        );

        budget.spend();  // refuses with a 429 once today's allowance is used up

        try {
            Map<String, Object> response = http.post()
                    .uri(baseUrl + "/v1/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
            return wordsIn(response);
        } catch (RestClientResponseException refused) {
            // Anthropic answered, but with an error (wrong key, retired model, out of credit): 502.
            log.warn("Anthropic answered {}: {}", refused.getStatusCode().value(), shorten(refused.getResponseBodyAsString()));
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Anthropic answered " + refused.getStatusCode().value() + ": " + shorten(refused.getResponseBodyAsString()));
        } catch (RestClientException unreachable) {
            // No answer at all: no network, or it took too long.
            log.warn("Could not reach Anthropic: {}", unreachable.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not reach Anthropic: " + unreachable.getMessage());
        }
    }

    /**
     * Pulls the words out of Anthropic's answer, which looks like this:
     *
     *   { "stop_reason": "end_turn",
     *     "content": [ { "type": "text", "text": "Alreet pet?" } ] }
     *
     * "content" is a list of blocks, and not all of them have to be text, so each block is
     * checked and only the ones whose type is "text" are used.
     */
    private static String wordsIn(Map<String, Object> response) {
        if (response == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Anthropic sent an empty answer.");
        }
        if ("refusal".equals(response.get("stop_reason"))) {
            // The model declined to answer. That is about the learner's line, not a fault in a
            // service, so it is a 400 and the turn is not saved.
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The character could not answer that. Try saying it another way.");
        }

        StringBuilder words = new StringBuilder();
        if (response.get("content") instanceof List<?> blocks) {
            for (Object block : blocks) {
                if (block instanceof Map<?, ?> fields
                        && "text".equals(fields.get("type"))
                        && fields.get("text") instanceof String text) {
                    words.append(text);
                }
            }
        }
        String reply = words.toString().strip();
        if (reply.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Anthropic sent an answer with no words in it.");
        }
        return reply;
    }

    private static String shorten(String text) {
        if (text == null) {
            return "";
        }
        return text.length() > 300 ? text.substring(0, 300) + "..." : text;
    }
}

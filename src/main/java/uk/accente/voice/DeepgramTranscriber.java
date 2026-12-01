package uk.accente.voice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.config.Budget;

import java.util.List;
import java.util.Map;

/**
 * The real Transcriber: Deepgram turns a recording into words.
 *
 * What is sent is the recording itself (raw bytes, labelled with its format). The answer is
 * JSON with the transcript a few levels down:
 *
 *   { "results": { "channels": [ { "alternatives": [ { "transcript": "sorry could you..." } ] } ] } }
 *
 * Their documentation for this call: https://developers.deepgram.com/docs/pre-recorded-audio
 */
public class DeepgramTranscriber implements Transcriber {

    private static final Logger log = LoggerFactory.getLogger(DeepgramTranscriber.class);

    private final RestClient http;
    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final String language;
    private final Budget budget;

    public DeepgramTranscriber(RestClient http, String baseUrl, String apiKey, String model, String language,
                               Budget budget) {
        this.http = http;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.language = language;
        this.budget = budget;
    }

    @Override
    @SuppressWarnings("unchecked")
    public String transcribe(byte[] audio, String contentType) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No ear yet. Set the DEEPGRAM_API_KEY environment variable, or run with ACCENTE_OFFLINE=true.");
        }

        MediaType format = formatOf(contentType);
        budget.spend();

        try {
            Map<String, Object> response = http.post()
                    // smart_format adds capitals and punctuation, which reads better on screen.
                    .uri(baseUrl + "/v1/listen?model={model}&language={language}&smart_format=true", model, language)
                    .header("Authorization", "Token " + apiKey)
                    .contentType(format)
                    .body(audio)
                    .retrieve()
                    .body(Map.class);

            // Walk down to the transcript, one level at a time.
            Map<String, Object> results = (Map<String, Object>) response.get("results");
            List<Map<String, Object>> channels = (List<Map<String, Object>>) results.get("channels");
            List<Map<String, Object>> alternatives = (List<Map<String, Object>>) channels.get(0).get("alternatives");
            String transcript = (String) alternatives.get(0).get("transcript");
            return transcript == null ? "" : transcript.strip();
        } catch (RestClientResponseException refused) {
            log.warn("Deepgram answered {}: {}", refused.getStatusCode().value(), shorten(refused.getResponseBodyAsString()));
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Deepgram answered " + refused.getStatusCode().value() + ": " + shorten(refused.getResponseBodyAsString()));
        } catch (RestClientException unreachable) {
            log.warn("Could not reach Deepgram: {}", unreachable.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not reach Deepgram: " + unreachable.getMessage());
        } catch (NullPointerException | IndexOutOfBoundsException | ClassCastException odd) {
            // The answer did not have the shape above. Treat it as "heard nothing" and let the
            // caller ask the learner to try again.
            return "";
        }
    }

    /**
     * The label to put on the recording. If the browser gave none, or gave one that makes no
     * sense, the recording is sent as "just bytes" (octet-stream) and Deepgram works the format
     * out for itself.
     */
    private static MediaType formatOf(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (IllegalArgumentException notALabel) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    private static String shorten(String text) {
        if (text == null) {
            return "";
        }
        return text.length() > 300 ? text.substring(0, 300) + "..." : text;
    }
}

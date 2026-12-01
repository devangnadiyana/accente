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

import java.util.Map;

/**
 * The real Voice: ElevenLabs turns a line of text into an MP3.
 *
 * ElevenLabs sends back the sound itself, so the answer is read as raw bytes, not JSON.
 *
 * Their documentation for this call: https://elevenlabs.io/docs/api-reference/text-to-speech/convert
 */
public class ElevenLabsVoice implements Voice {

    private static final Logger log = LoggerFactory.getLogger(ElevenLabsVoice.class);

    private final RestClient http;
    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final Budget budget;

    public ElevenLabsVoice(RestClient http, String baseUrl, String apiKey, String model, Budget budget) {
        this.http = http;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.budget = budget;
    }

    @Override
    public Audio say(String text, String voiceId, double speed) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No voice yet. Set the ELEVENLABS_API_KEY environment variable, or run with ACCENTE_OFFLINE=true.");
        }
        if (voiceId == null || voiceId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No voice chosen. Set ELEVENLABS_VOICE_ID to a voice id from the ElevenLabs voice library.");
        }

        Map<String, Object> body = Map.of(
                "text", text,
                "model_id", model,
                "voice_settings", Map.of("speed", speed));

        budget.spend();

        try {
            byte[] mp3 = http.post()
                    // {voice} is a blank that Spring fills with voiceId, escaping it safely.
                    .uri(baseUrl + "/v1/text-to-speech/{voice}?output_format=mp3_44100_128", voiceId)
                    .header("xi-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(byte[].class);
            if (mp3 == null || mp3.length == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "ElevenLabs answered with no sound.");
            }
            return new Audio(mp3, "audio/mpeg");
        } catch (RestClientResponseException refused) {
            log.warn("ElevenLabs answered {}: {}", refused.getStatusCode().value(), shorten(refused.getResponseBodyAsString()));
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "ElevenLabs answered " + refused.getStatusCode().value() + ": " + shorten(refused.getResponseBodyAsString()));
        } catch (RestClientException unreachable) {
            log.warn("Could not reach ElevenLabs: {}", unreachable.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not reach ElevenLabs: " + unreachable.getMessage());
        }
    }

    private static String shorten(String text) {
        if (text == null) {
            return "";
        }
        return text.length() > 300 ? text.substring(0, 300) + "..." : text;
    }
}

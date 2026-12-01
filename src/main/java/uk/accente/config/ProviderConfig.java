package uk.accente.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import uk.accente.llm.AnthropicChat;
import uk.accente.llm.ChatModel;
import uk.accente.llm.ScriptedChat;
import uk.accente.voice.DeepgramTranscriber;
import uk.accente.voice.ElevenLabsVoice;
import uk.accente.voice.ScriptedTranscriber;
import uk.accente.voice.ToneVoice;
import uk.accente.voice.Transcriber;
import uk.accente.voice.Voice;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Decides which AI, which voice and which speech-to-text the app runs with.
 *
 * With accente.offline=true it uses the stand-ins (scripted replies, beeps, a scripted
 * listener), so no keys are needed. That is how the tests run. Otherwise it uses the real
 * services: Anthropic, ElevenLabs and Deepgram.
 */
@Configuration
public class ProviderConfig {

    /**
     * One HTTP client shared by the three real providers. It gives up after 10 seconds if it
     * can't connect and after 60 if no answer comes back, so one stuck call can't leave a
     * learner waiting for ever.
     */
    @Bean
    public RestClient http() {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(client);
        factory.setReadTimeout(Duration.ofSeconds(60));
        return RestClient.builder().requestFactory(factory).build();
    }

    /** The AI model. */
    @Bean
    public ChatModel chatModel(@Value("${accente.offline:false}") boolean offline,
                               @Value("${anthropic.url:https://api.anthropic.com}") String url,
                               @Value("${anthropic.api.key:}") String apiKey,
                               @Value("${anthropic.model:claude-haiku-5-5}") String model,
                               RestClient http, Budget budget) {
        if (offline) {
            return new ScriptedChat();
        }
        return new AnthropicChat(http, url, apiKey, model, budget);
    }

    /** Text to speech. */
    @Bean
    public Voice voice(@Value("${accente.offline:false}") boolean offline,
                       @Value("${elevenlabs.url:https://api.elevenlabs.io}") String url,
                       @Value("${elevenlabs.api.key:}") String apiKey,
                       @Value("${elevenlabs.model:eleven_multilingual_v2}") String model,
                       RestClient http, Budget budget) {
        if (offline) {
            return new ToneVoice();
        }
        return new ElevenLabsVoice(http, url, apiKey, model, budget);
    }

    /** Speech to text. */
    @Bean
    public Transcriber transcriber(@Value("${accente.offline:false}") boolean offline,
                                   @Value("${deepgram.url:https://api.deepgram.com}") String url,
                                   @Value("${deepgram.api.key:}") String apiKey,
                                   @Value("${deepgram.model:nova-3}") String model,
                                   @Value("${deepgram.language:en}") String language,
                                   RestClient http, Budget budget) {
        if (offline) {
            return new ScriptedTranscriber();
        }
        return new DeepgramTranscriber(http, url, apiKey, model, language, budget);
    }
}

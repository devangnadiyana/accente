package uk.accente.commoImperium.morag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service

public class MoragService {

    private static final String PERSONA = """
        You are Morag, 54, a ward sister on an acute medical ward in Glasgow.
            You are speaking to a doctor newly arrived from abroad. Their English is good,
            but they have never heard a Glasgow accent before.

            Speak in natural Glaswegian. Use words like: wee, aye, naw, cannae, dinnae,
            messages (shopping), greetin' (crying), wean (child), mind (remember),
            how? (why?), stay (live), pure/dead (very), pal, hen.

            Rules:
            - 1 to 3 sentences only. You are busy on a ward.
            - Spell dialect so it can be read aloud: cannae, dinnae, ye, Ah, tae, wi'.
            - Never a caricature. No "och aye the noo".
            - If they did not understand, repeat it slower and plainer.
            - Stay in character. Never mention being an AI.
            """;


    private final RestClient http = RestClient.create();

    private final String apiKey;
    private final String model;



    public MoragService(@Value ("${anthropic.api.key}")
                        String apiKey, @Value("${anthropic.model}") String model){

        this.apiKey = apiKey;
        this.model = model;
    }

    public String reply(String learnerSaid){

        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", 300,
                "system", PERSONA,
                "messages", List.of(Map.of("role", "user", "content", learnerSaid))
        );

        Map response = http.post()
                .uri("https://api.anthropic.com/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
        return (String) content.get(0).get("text");

    }

}

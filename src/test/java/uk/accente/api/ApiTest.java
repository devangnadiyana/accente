package uk.accente.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import uk.accente.atlas.AtlasFeature;
import uk.accente.atlas.AtlasLoader;
import uk.accente.check.Clip;
import uk.accente.check.ClipLoader;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Every address the app answers on, called the way a browser would call it.
 *
 * MockMvc sends a request through the whole of Spring with no real server: the address is
 * matched to a controller, the values are read, the method runs and the answer becomes JSON.
 * So these tests catch what the others can't: a wrong address, a misspelt parameter, a status
 * code the front end doesn't expect.
 *
 * Where a test needs a sentence or a feature from the data files, it asks the Atlas or the
 * clip list. Nothing is copied in here, so those files can be reworded without breaking tests.
 */
@SpringBootTest
@TestPropertySource("classpath:accente-test.properties")
class ApiTest {

    private static final String JOHNNY_1 = "Alreet pet? Where ye gannin the day?";

    @Autowired
    WebApplicationContext context;

    @Autowired
    AtlasLoader atlas;

    @Autowired
    ClipLoader clips;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    // ------------------------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------------------------

    /** Pulls one text field out of a JSON answer: field("{\"id\":\"abc\"}", "id") is "abc". */
    private static String field(String json, String name) {
        Matcher found = Pattern.compile("\"" + name + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        assertTrue(found.find(), "no field '" + name + "' in " + json);
        return found.group(1);
    }

    private String postJson(String address, String json) throws Exception {
        return mvc.perform(post(address).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    /** Starts a chat with Johnny and returns its id. */
    private String newChat() throws Exception {
        return field(postJson("/api/reply", """
                {"persona":"newcastle_johnny","text":"Hello"}"""), "conversationId");
    }

    /** Makes a piece of text safe to put between double quotes in JSON. */
    private static String quoted(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** What the Atlas finds in Johnny's first line. There must be something, or the tests using it prove nothing. */
    private List<AtlasFeature> inJohnnysFirstLine() {
        List<AtlasFeature> features = atlas.featuresIn("newcastle", JOHNNY_1);
        assertTrue(!features.isEmpty(), "the Atlas no longer finds anything in: " + JOHNNY_1);
        return features;
    }

    private static MockMultipartFile recording(int bytes) {
        return new MockMultipartFile("audio", "turn.webm", "audio/webm", new byte[bytes]);
    }

    // ------------------------------------------------------------------------------------------
    // Reference data
    // ------------------------------------------------------------------------------------------

    @Test
    void health() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.app").value("accente"));
    }

    @Test
    void citiesAndCharacters() throws Exception {
        mvc.perform(get("/api/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("glasgow"))
                .andExpect(jsonPath("$[1]").value("newcastle"));

        mvc.perform(get("/api/personas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].id").value("birmingham_wesley"))   // sorted by id
                .andExpect(jsonPath("$[0].hasAtlas").value(false))
                .andExpect(jsonPath("$[2].id").value("glasgow_morag"))
                .andExpect(jsonPath("$[2].name").value("Morag"))
                .andExpect(jsonPath("$[2].city").value("glasgow"))
                .andExpect(jsonPath("$[2].hasAtlas").value(true))
                .andExpect(jsonPath("$[2].prompt").doesNotExist());           // our instructions stay private
    }

    @Test
    void atlas() throws Exception {
        mvc.perform(get("/api/atlas").param("city", "newcastle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(atlas.featuresOf("newcastle").size()))
                .andExpect(jsonPath("$[0].id").value(atlas.featuresOf("newcastle").get(0).id()))
                .andExpect(jsonPath("$[0].city").value("newcastle"))
                .andExpect(jsonPath("$[0].layer").isNotEmpty())
                .andExpect(jsonPath("$[0].level").isNumber())
                .andExpect(jsonPath("$[0].name").isNotEmpty())
                .andExpect(jsonPath("$[0].cues").isArray());

        mvc.perform(get("/api/atlas").param("city", "edinburgh")).andExpect(status().isNotFound());
        mvc.perform(get("/api/atlas")).andExpect(status().isBadRequest());   // city left out
    }

    // ------------------------------------------------------------------------------------------
    // Typed conversation
    // ------------------------------------------------------------------------------------------

    @Test
    void replyFromTheAddressBar() throws Exception {
        mvc.perform(get("/api/reply").param("persona", "newcastle_johnny").param("text", "Hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").isNotEmpty())
                .andExpect(jsonPath("$.speaker").value("Johnny Dogs"))
                .andExpect(jsonPath("$.you").value("Hello"))
                .andExpect(jsonPath("$.reply").value(JOHNNY_1))
                .andExpect(jsonPath("$.askedForRepeat").value(false))
                .andExpect(jsonPath("$.missedFeatures").isEmpty())
                .andExpect(jsonPath("$.audioUrl").isNotEmpty());

        mvc.perform(get("/api/reply")).andExpect(status().isBadRequest());                       // text left out
        mvc.perform(get("/api/reply").param("text", "  ")).andExpect(status().isBadRequest());   // text empty
        mvc.perform(get("/api/reply").param("persona", "nobody").param("text", "Hello")).andExpect(status().isNotFound());
        mvc.perform(get("/api/reply").param("conversation", "no-such-chat").param("text", "Hello")).andExpect(status().isNotFound());
    }

    @Test
    void aWholeChatByPostThenItsBreakdownsTranscriptAndSummary() throws Exception {
        AtlasFeature first = inJohnnysFirstLine().get(0);
        String chat = newChat();

        mvc.perform(post("/api/reply").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conversation\":\"" + chat + "\",\"text\":\"Sorry?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value(chat))
                .andExpect(jsonPath("$.askedForRepeat").value(true))
                .andExpect(jsonPath("$.missedFeatures[0]").value(first.name()));

        mvc.perform(get("/api/breakdowns").param("conversation", chat))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].youSaid").value("Sorry?"))
                .andExpect(jsonPath("$[0].line").value(JOHNNY_1))
                .andExpect(jsonPath("$[0].features[0].id").value(first.id()))
                .andExpect(jsonPath("$[0].features[0].plain").isNotEmpty());

        mvc.perform(get("/api/conversations/{id}", chat))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.persona").value("newcastle_johnny"))
                .andExpect(jsonPath("$.speaker").value("Johnny Dogs"))
                .andExpect(jsonPath("$.city").value("newcastle"))
                .andExpect(jsonPath("$.lines.length()").value(4))
                .andExpect(jsonPath("$.lines[0].role").value("user"))
                .andExpect(jsonPath("$.lines[0].text").value("Hello"))
                .andExpect(jsonPath("$.lines[1].role").value("assistant"))
                .andExpect(jsonPath("$.lines[1].at").isNotEmpty());

        mvc.perform(get("/api/conversations/{id}/summary", chat))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yourTurns").value(2))
                .andExpect(jsonPath("$.repeatsAskedFor").value(1))
                .andExpect(jsonPath("$.missed[0].line").value(JOHNNY_1))
                .andExpect(jsonPath("$.profile").doesNotExist());            // nobody was signed in
    }

    @Test
    void aChatCanStartWithTheCharacterSpeakingFirst() throws Exception {
        String opening = mvc.perform(post("/api/conversations").contentType(MediaType.APPLICATION_JSON).content("""
                        {"persona":"newcastle_johnny"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.speaker").value("Johnny Dogs"))
                .andExpect(jsonPath("$.reply").value(JOHNNY_1))
                .andExpect(jsonPath("$.you").doesNotExist())
                .andExpect(jsonPath("$.audioUrl").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        // the learner's first line can already be a request for a repeat
        mvc.perform(post("/api/reply").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conversation\":\"" + field(opening, "conversationId") + "\",\"text\":\"Pardon?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.askedForRepeat").value(true));

        mvc.perform(post("/api/conversations").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.speaker").value("Morag"));
        mvc.perform(post("/api/conversations").contentType(MediaType.APPLICATION_JSON).content("""
                {"persona":"nobody"}""")).andExpect(status().isNotFound());
    }

    @Test
    void unknownChatsAre404() throws Exception {
        mvc.perform(get("/api/breakdowns").param("conversation", "no-such-chat")).andExpect(status().isNotFound());
        mvc.perform(get("/api/breakdowns")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/conversations/no-such-chat")).andExpect(status().isNotFound());
        mvc.perform(get("/api/conversations/no-such-chat/summary")).andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------------------------------
    // Voice
    // ------------------------------------------------------------------------------------------

    @Test
    void sayReturnsSoundNotJson() throws Exception {
        byte[] sound = mvc.perform(get("/api/say").param("text", "Bed three, pal"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("audio/wav"))
                .andReturn().getResponse().getContentAsByteArray();
        assertTrue(sound.length > 44, "a WAV file is more than its 44-byte label");
        assertEquals("RIFF", new String(sound, 0, 4));

        // the character's latest line in a chat
        mvc.perform(get("/api/say").param("conversation", newChat()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("audio/wav"));

        mvc.perform(get("/api/say")).andExpect(status().isBadRequest());                          // nothing to say
        mvc.perform(get("/api/say").param("conversation", "no-such-chat")).andExpect(status().isNotFound());
        mvc.perform(get("/api/say").param("text", "hello").param("speed", "fast")).andExpect(status().isBadRequest());
    }

    @Test
    void transcribeTurnsARecordingIntoWords() throws Exception {
        // The offline ear picks its line from the size of the recording: 1 byte is the "sorry" line.
        mvc.perform(multipart("/api/transcribe").file(recording(1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Sorry, could you say that again?"));

        mvc.perform(multipart("/api/transcribe").file(recording(0))).andExpect(status().isBadRequest());   // an empty recording
        mvc.perform(multipart("/api/transcribe")).andExpect(status().isBadRequest());                      // no recording at all
    }

    @Test
    void talkIsHearingAndReplyingInOneRequest() throws Exception {
        // 3 bytes is heard as "Hello, nice to meet you."
        String first = mvc.perform(multipart("/api/talk").file(recording(3)).param("persona", "newcastle_johnny"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.you").value("Hello, nice to meet you."))
                .andExpect(jsonPath("$.reply").value(JOHNNY_1))
                .andExpect(jsonPath("$.askedForRepeat").value(false))
                .andReturn().getResponse().getContentAsString();

        // 1 byte is heard as "Sorry, could you say that again?", which is a request for a repeat
        mvc.perform(multipart("/api/talk").file(recording(1)).param("conversation", field(first, "conversationId")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.you").value("Sorry, could you say that again?"))
                .andExpect(jsonPath("$.askedForRepeat").value(true));
    }

    // ------------------------------------------------------------------------------------------
    // Learners
    // ------------------------------------------------------------------------------------------

    @Test
    void signingUpAndReadingTheProfile() throws Exception {
        String learner = field(postJson("/api/learners", """
                {"name":"Asha","city":"Newcastle","firstLanguage":"Hindi"}"""), "id");

        mvc.perform(get("/api/learners/{id}", learner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha"))
                .andExpect(jsonPath("$.city").value("newcastle"))
                .andExpect(jsonPath("$.firstLanguage").value("Hindi"))
                .andExpect(jsonPath("$.difficulty").value("MEDIUM"))
                .andExpect(jsonPath("$.joined").isNotEmpty());

        mvc.perform(get("/api/learners/{id}/profile", learner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("newcastle"))
                .andExpect(jsonPath("$.difficulty").value("MEDIUM"))
                .andExpect(jsonPath("$.speed").value(1.0))
                .andExpect(jsonPath("$.featuresMet").value(0))
                .andExpect(jsonPath("$.weak").isEmpty())
                .andExpect(jsonPath("$.next.length()").value(3))
                .andExpect(jsonPath("$.course[0].status").value("new"));

        // a chat started with the learner's id shows up in the profile
        String chat = field(postJson("/api/reply", "{\"persona\":\"newcastle_johnny\",\"learner\":\"" + learner + "\",\"text\":\"Hello\"}"), "conversationId");
        postJson("/api/reply", "{\"conversation\":\"" + chat + "\",\"text\":\"Pardon?\"}");
        int inTheLine = inJohnnysFirstLine().size();
        mvc.perform(get("/api/learners/{id}/profile", learner))
                .andExpect(jsonPath("$.featuresMet").value(inTheLine))
                .andExpect(jsonPath("$.weak.length()").value(Math.min(3, inTheLine)));
        mvc.perform(get("/api/conversations/{id}/summary", chat))
                .andExpect(jsonPath("$.profile.learnerId").value(learner));

        // and in the learner's history
        mvc.perform(get("/api/learners/{id}/conversations", learner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].conversationId").value(chat))
                .andExpect(jsonPath("$[0].speaker").value("Johnny Dogs"))
                .andExpect(jsonPath("$[0].startedAt").isNotEmpty());
    }

    @Test
    void badSignUpsAndUnknownLearners() throws Exception {
        mvc.perform(post("/api/learners").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Asha","city":"Atlantis"}""")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/learners").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/learners/no-such-learner")).andExpect(status().isNotFound());
        mvc.perform(get("/api/learners/no-such-learner/profile")).andExpect(status().isNotFound());
        mvc.perform(get("/api/learners/no-such-learner/conversations")).andExpect(status().isNotFound());
        mvc.perform(get("/api/reply").param("learner", "no-such-learner").param("text", "Hello")).andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------------------------------
    // The listening check
    // ------------------------------------------------------------------------------------------

    @Test
    void theListeningCheckRoundTrip() throws Exception {
        Clip clip = clips.find("ncl-01");
        String started = postJson("/api/check/start", """
                {"city":"newcastle"}""");
        String check = field(started, "checkId");
        assertTrue(!started.contains(clip.said()), "the words of a clip must not be sent before it is answered: " + started);

        mvc.perform(post("/api/check/start").contentType(MediaType.APPLICATION_JSON).content("""
                        {"city":"newcastle"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("newcastle"))
                .andExpect(jsonPath("$.clips.length()").value(12))
                .andExpect(jsonPath("$.clips[0].clip").value("ncl-01"))
                .andExpect(jsonPath("$.clips[0].audioUrl").value("/api/check/clips/ncl-01/audio"))
                .andExpect(jsonPath("$.clips[0].recorded").value(clips.hasRecording(clip)));

        String answer = "{\"clip\":\"ncl-01\",\"typed\":" + quoted(clip.said()) + "}";
        mvc.perform(post("/api/check/{id}/answer", check).contentType(MediaType.APPLICATION_JSON).content(answer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clip").value("ncl-01"))
                .andExpect(jsonPath("$.score").value(100))
                .andExpect(jsonPath("$.understood").value(true))
                .andExpect(jsonPath("$.said").value(clip.said()))
                .andExpect(jsonPath("$.plain").value(clip.plain()))
                .andExpect(jsonPath("$.answered").value(1))
                .andExpect(jsonPath("$.total").value(12));

        // the same clip again: 409 Conflict
        mvc.perform(post("/api/check/{id}/answer", check).contentType(MediaType.APPLICATION_JSON).content(answer))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/check/{id}", check))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answered").value(1))
                .andExpect(jsonPath("$.total").value(12))
                .andExpect(jsonPath("$.finished").value(false))
                .andExpect(jsonPath("$.score").value(100))
                .andExpect(jsonPath("$.clips[0].typed").value(clip.said()))
                .andExpect(jsonPath("$.toPractise").isEmpty());
    }

    @Test
    void badChecks() throws Exception {
        mvc.perform(post("/api/check/start").contentType(MediaType.APPLICATION_JSON).content("""
                {"city":"edinburgh"}""")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/check/no-such-check")).andExpect(status().isNotFound());
        mvc.perform(post("/api/check/no-such-check/answer").contentType(MediaType.APPLICATION_JSON).content("""
                {"clip":"ncl-01","typed":"hello"}""")).andExpect(status().isNotFound());
    }

    @Test
    void theSoundOfAClipIsTheRecordingOrTheStandInVoiceSayingSo() throws Exception {
        // This test has two halves because the answer changes on the day ncl-01.mp3 is added to
        // src/main/resources/recordings/newcastle. Both halves are correct behaviour.
        if (clips.hasRecording(clips.find("ncl-01"))) {
            mvc.perform(get("/api/check/clips/ncl-01/audio"))
                    .andExpect(status().isOk())
                    .andExpect(header().doesNotExist("X-Accente-Placeholder"))
                    .andExpect(content().contentType("audio/mpeg"));
        } else {
            mvc.perform(get("/api/check/clips/ncl-01/audio"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("X-Accente-Placeholder", "true"))
                    .andExpect(content().contentType("audio/wav"));
        }

        mvc.perform(get("/api/check/clips/ncl-99/audio")).andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------------------------------
    // The private numbers page
    // ------------------------------------------------------------------------------------------

    @Test
    void statsNeedTheAdminToken() throws Exception {
        mvc.perform(get("/api/admin/stats")).andExpect(status().isNotFound());
        mvc.perform(get("/api/admin/stats").header("X-Admin-Token", "a-guess")).andExpect(status().isNotFound());

        // "test-token" is set in src/test/resources/accente-test.properties
        mvc.perform(get("/api/admin/stats").header("X-Admin-Token", "test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cities.newcastle.checksStarted").isNumber())
                .andExpect(jsonPath("$.cities.glasgow.learners").isNumber())
                .andExpect(jsonPath("$.conversations").isNumber())
                .andExpect(jsonPath("$.repeatsAskedFor").isNumber())
                .andExpect(jsonPath("$.paidCallsToday").value(0))            // offline: nothing was paid for
                .andExpect(jsonPath("$.paidCallsAllowedPerDay").value(1500));
    }
}

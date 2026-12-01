package uk.accente.atlas;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import uk.accente.text.Words;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The Atlas: for each city, the list of things about its accent that trip newcomers up.
 *
 * It reads src/main/resources/atlas/glasgow.txt and newcastle.txt once, when the app starts,
 * the same way RepairDetector reads Sorry.txt. After that it answers three questions:
 *
 *   featuresOf("glasgow")              every feature of that city, in file order
 *   find("gla.nae")                    one feature by its id
 *   featuresIn("glasgow", "Ah cannae") which features appear in this line?
 *
 * The third one is the diagnosis. When a learner says "sorry?", the app asks the Atlas what was
 * in the line they missed, and that is how a breakdown gets a probable cause.
 *
 * To add a city: write atlas/<city>.txt and add the name to CITIES. No other Java changes.
 */
@Service
public class AtlasLoader {

    public static final List<String> CITIES = List.of("glasgow", "newcastle");
    public static final Set<String> LAYERS = Set.of("sounds", "rhythm", "linking", "words", "grammar", "meaning");

    // LinkedHashMap remembers the order things were put in, so cities() lists them as written above.
    private final Map<String, List<AtlasFeature>> byCity = new LinkedHashMap<>();
    private final Map<String, AtlasFeature> byId = new HashMap<>();
    // feature id -> each of its cues, already split into words. Done once here so that
    // featuresIn does not redo the splitting on every turn of every chat.
    private final Map<String, List<List<String>>> cueWords = new HashMap<>();

    public AtlasLoader() throws IOException {
        for (String city : CITIES) {
            load(city);
        }
    }

    private void load(String city) throws IOException {
        String path = "atlas/" + city + ".txt";
        List<AtlasFeature> features = new ArrayList<>();
        ClassPathResource file = new ClassPathResource(path);
        try (var reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.trim().startsWith("#")) {
                    continue;
                }
                // The -1 keeps empty fields at the end of a line. Without it, a line whose last
                // field is empty would come back one field short.
                String[] field = line.split("\\|", -1);
                if (field.length != 9) {
                    // Fail at start-up, loudly, with the line number. A typo in a data file should
                    // stop the app here, not surface weeks later as a missing feature.
                    throw new IllegalStateException(path + " line " + lineNumber
                            + ": expected 9 fields separated by |, found " + field.length);
                }
                String id = field[0].trim();
                String layer = field[1].trim();
                if (!LAYERS.contains(layer)) {
                    throw new IllegalStateException(path + " line " + lineNumber
                            + ": '" + layer + "' is not a layer. Use one of " + LAYERS);
                }
                int level = Integer.parseInt(field[2].trim());

                List<String> cues = new ArrayList<>();
                List<List<String>> cuesAsWords = new ArrayList<>();
                for (String cue : field[4].split(",")) {
                    List<String> words = Words.of(cue);
                    if (!words.isEmpty()) {
                        cues.add(cue.trim());
                        cuesAsWords.add(words);
                    }
                }

                AtlasFeature feature = new AtlasFeature(id, city, layer, level, field[3].trim(),
                        List.copyOf(cues), field[5].trim(), field[6].trim(), field[7].trim(), field[8].trim());
                if (byId.put(id, feature) != null) {
                    throw new IllegalStateException(path + " line " + lineNumber
                            + ": the id '" + id + "' is used twice");
                }
                cueWords.put(id, cuesAsWords);
                features.add(feature);
            }
        }
        byCity.put(city, List.copyOf(features));
    }

    public List<String> cities() {
        return new ArrayList<>(byCity.keySet());
    }

    public boolean knows(String city) {
        return city != null && byCity.containsKey(city.toLowerCase(Locale.ROOT));
    }

    /** Every feature of a city. A city with no Atlas yet (Edinburgh, say) gives an empty list. */
    public List<AtlasFeature> featuresOf(String city) {
        if (city == null) {
            return List.of();
        }
        return byCity.getOrDefault(city.toLowerCase(Locale.ROOT), List.of());
    }

    /** One feature by id, or null if there is no such id. */
    public AtlasFeature find(String featureId) {
        return byId.get(featureId);
    }

    /** Ids to features, skipping any id that is no longer in the files. */
    public List<AtlasFeature> findAll(List<String> featureIds) {
        List<AtlasFeature> found = new ArrayList<>();
        for (String id : featureIds) {
            AtlasFeature feature = byId.get(id);
            if (feature != null) {
                found.add(feature);
            }
        }
        return found;
    }

    /**
     * Which of the city's features appear in this line?
     * A feature counts if any one of its cues is in the line as whole words.
     */
    public List<AtlasFeature> featuresIn(String city, String line) {
        List<String> words = Words.of(line);
        List<AtlasFeature> found = new ArrayList<>();
        for (AtlasFeature feature : featuresOf(city)) {
            for (List<String> cue : cueWords.get(feature.id())) {
                if (Words.contains(words, cue)) {
                    found.add(feature);
                    break; // one cue is enough; move on to the next feature
                }
            }
        }
        return found;
    }
}

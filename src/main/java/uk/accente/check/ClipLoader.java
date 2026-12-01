package uk.accente.check;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import uk.accente.atlas.AtlasLoader;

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

/**
 * The catalogue of listening-check sentences, read from src/main/resources/clips/<city>.txt.
 *
 * It works like AtlasLoader, with one extra safety check: every feature a clip claims to test
 * must exist in the Atlas. Rename a feature in the Atlas and forget the clips file, and the app
 * refuses to start and names the line. A crash at start-up is cheap. A listening check that
 * quietly stopped testing something is not.
 */
@Service
public class ClipLoader {

    private final Map<String, List<Clip>> byCity = new LinkedHashMap<>();
    private final Map<String, Clip> byId = new HashMap<>();

    public ClipLoader(AtlasLoader atlas) throws IOException {
        for (String city : atlas.cities()) {
            load(city, atlas);
        }
    }

    private void load(String city, AtlasLoader atlas) throws IOException {
        String path = "clips/" + city + ".txt";
        List<Clip> clips = new ArrayList<>();
        ClassPathResource file = new ClassPathResource(path);
        try (var reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.trim().startsWith("#")) {
                    continue;
                }
                String[] field = line.split("\\|", -1);
                if (field.length != 5) {
                    throw new IllegalStateException(path + " line " + lineNumber
                            + ": expected 5 fields separated by |, found " + field.length);
                }
                String id = field[0].trim();
                int level = Integer.parseInt(field[1].trim());
                List<String> featureIds = new ArrayList<>();
                for (String featureId : field[2].split(",")) {
                    String trimmed = featureId.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    if (atlas.find(trimmed) == null) {
                        throw new IllegalStateException(path + " line " + lineNumber
                                + ": '" + trimmed + "' is not a feature in the Atlas");
                    }
                    featureIds.add(trimmed);
                }
                Clip clip = new Clip(id, city, level, List.copyOf(featureIds), field[3].trim(), field[4].trim());
                if (byId.put(id, clip) != null) {
                    throw new IllegalStateException(path + " line " + lineNumber + ": the id '" + id + "' is used twice");
                }
                clips.add(clip);
            }
        }
        byCity.put(city, List.copyOf(clips));
    }

    /** The clips of a city, in file order (easy ones first). */
    public List<Clip> clipsOf(String city) {
        if (city == null) {
            return List.of();
        }
        return byCity.getOrDefault(city.toLowerCase(Locale.ROOT), List.of());
    }

    /** One clip by id, or null. */
    public Clip find(String clipId) {
        return byId.get(clipId);
    }

    /** Has a local speaker's recording of this clip been added to src/main/resources/recordings yet? */
    public boolean hasRecording(Clip clip) {
        return new ClassPathResource(clip.recordingPath()).exists();
    }
}

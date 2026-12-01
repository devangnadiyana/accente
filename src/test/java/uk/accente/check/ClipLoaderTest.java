package uk.accente.check;

import org.junit.jupiter.api.Test;
import uk.accente.atlas.AtlasLoader;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClipLoaderTest {

    @Test
    void eachCityHasTwelveClips() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        ClipLoader clips = new ClipLoader(atlas);
        for (String city : atlas.cities()) {
            assertEquals(12, clips.clipsOf(city).size(), city);
        }
        assertTrue(clips.clipsOf("edinburgh").isEmpty());
    }

    @Test
    void everyClipHasWordsAPlainVersionAndRealFeatures() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        ClipLoader clips = new ClipLoader(atlas);
        for (String city : atlas.cities()) {
            for (Clip clip : clips.clipsOf(city)) {
                assertFalse(clip.said().isBlank(), clip.id());
                assertFalse(clip.plain().isBlank(), clip.id());
                assertFalse(clip.featureIds().isEmpty(), clip.id() + " tests no feature");
                for (String featureId : clip.featureIds()) {
                    assertNotNull(atlas.find(featureId), clip.id() + " names " + featureId);
                    assertEquals(city, atlas.find(featureId).city(), clip.id() + " borrows a feature from another city");
                }
            }
        }
    }

    @Test
    void theClipsStartEasyAndGetHarder() throws IOException {
        ClipLoader clips = new ClipLoader(new AtlasLoader());
        List<Clip> newcastle = clips.clipsOf("newcastle");
        for (int i = 1; i < newcastle.size(); i++) {
            assertTrue(newcastle.get(i).level() >= newcastle.get(i - 1).level(),
                    newcastle.get(i).id() + " is easier than the clip before it");
        }
    }

    @Test
    void aClipKnowsWhereItsRecordingBelongs() throws IOException {
        ClipLoader clips = new ClipLoader(new AtlasLoader());
        assertEquals("recordings/newcastle/ncl-03.mp3", clips.find("ncl-03").recordingPath());
        assertNull(clips.find("no-such-clip"));
    }
}

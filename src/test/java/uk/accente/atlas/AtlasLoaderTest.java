package uk.accente.atlas;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AtlasLoaderTest {

    private static List<String> ids(List<AtlasFeature> features) {
        List<String> ids = new ArrayList<>();
        for (AtlasFeature feature : features) {
            ids.add(feature.id());
        }
        return ids;
    }

    @Test
    void bothCitiesLoadWithAllSixLayers() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        assertEquals(List.of("glasgow", "newcastle"), atlas.cities());
        for (String city : atlas.cities()) {
            List<AtlasFeature> features = atlas.featuresOf(city);
            assertTrue(features.size() >= 40, city + " has only " + features.size() + " features");
            Set<String> layers = new HashSet<>();
            for (AtlasFeature feature : features) {
                layers.add(feature.layer());
            }
            assertEquals(AtlasLoader.LAYERS, layers, city + " is missing a layer");
        }
    }

    @Test
    void everyFeatureIsCompleteEnoughToTeachFrom() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        for (String city : atlas.cities()) {
            for (AtlasFeature feature : atlas.featuresOf(city)) {
                assertFalse(feature.name().isBlank(), feature.id() + " has no name");
                assertFalse(feature.example().isBlank(), feature.id() + " has no example");
                assertFalse(feature.plain().isBlank(), feature.id() + " has no plain English");
                assertTrue(feature.level() >= 1 && feature.level() <= 3, feature.id() + " has level " + feature.level());
                assertEquals(city, feature.city());
            }
        }
    }

    @Test
    void aLineIsTaggedWithTheFeaturesInIt() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        List<String> found = ids(atlas.featuresIn("glasgow", "Ah'm away tae get the messages."));
        assertTrue(found.contains("gla.messages"), "found " + found);
        assertTrue(found.contains("gla.away"), "found " + found);     // a two-word cue: "away tae"
        assertTrue(found.contains("gla.ah"), "found " + found);
        assertFalse(found.contains("gla.wee"), "found " + found);
    }

    @Test
    void geordieIsTaggedToo() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        List<String> found = ids(atlas.featuresIn("newcastle", "Howay man, I divvn't knaa where wor bairn is."));
        assertTrue(found.contains("ncl.howay"), "found " + found);
        assertTrue(found.contains("ncl.man"), "found " + found);
        assertTrue(found.contains("ncl.divvent"), "found " + found);
        assertTrue(found.contains("ncl.aa"), "found " + found);       // knaa
        assertTrue(found.contains("ncl.wor"), "found " + found);
        assertTrue(found.contains("ncl.bairn"), "found " + found);
    }

    @Test
    void aCueMustBeAWholeWord() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        // "weekend" contains the letters w-e-e but not the word "wee"
        assertFalse(ids(atlas.featuresIn("glasgow", "See you at the weekend.")).contains("gla.wee"));
        // plain English has nothing to tag
        assertTrue(atlas.featuresIn("glasgow", "Please take a seat over there.").isEmpty());
    }

    @Test
    void aCityWithNoAtlasGivesNothingAndDoesNotCrash() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        assertTrue(atlas.featuresOf("edinburgh").isEmpty());
        assertTrue(atlas.featuresIn("edinburgh", "Aye, ken.").isEmpty());
        assertTrue(atlas.featuresOf(null).isEmpty());
        assertFalse(atlas.knows("edinburgh"));
        assertTrue(atlas.knows("Glasgow"));                            // capitals do not matter
    }

    @Test
    void featuresCanBeLookedUpById() throws IOException {
        AtlasLoader atlas = new AtlasLoader();
        assertNotNull(atlas.find("ncl.canny"));
        assertEquals("newcastle", atlas.find("ncl.canny").city());
        assertNull(atlas.find("no.such.feature"));
        assertEquals(1, atlas.findAll(List.of("gla.wee", "no.such.feature")).size());
    }
}

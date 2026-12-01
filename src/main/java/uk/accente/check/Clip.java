package uk.accente.check;

import java.util.List;

/**
 * One recorded sentence in the listening check. One line of a clips file.
 *
 * id          "ncl-03"
 * city        "newcastle"
 * level       1 easy, 3 hard
 * featureIds  the Atlas features this sentence was written to test
 * said        the words on the recording, in dialect spelling
 * plain       the same sentence in plain English
 *
 * The learner is sent the id and the sound, and never "said" or "plain" until they have answered.
 */
public record Clip(String id, String city, int level, List<String> featureIds, String said, String plain) {

    /** Where the recording lives once it exists, inside src/main/resources: recordings/newcastle/ncl-03.mp3 */
    public String recordingPath() {
        return "recordings/" + city + "/" + id + ".mp3";
    }
}

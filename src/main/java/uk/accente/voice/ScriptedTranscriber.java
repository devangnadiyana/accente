package uk.accente.voice;

import java.util.List;

/**
 * The stand-in Transcriber: it cannot hear, so it picks a line from a short list.
 * Used when accente.offline=true.
 *
 * The line is chosen from the SIZE of the recording, not at random. The same recording always
 * gives the same words, so a test can send a recording of a known size and know what comes back.
 * An empty recording gives an empty string, like a real ear hearing silence.
 */
public class ScriptedTranscriber implements Transcriber {

    static final List<String> LINES = List.of(
            "Hello, nice to meet you.",
            "Sorry, could you say that again?",
            "Okay, thank you.");

    @Override
    public String transcribe(byte[] audio, String contentType) {
        if (audio == null || audio.length == 0) {
            return "";
        }
        return LINES.get(audio.length % LINES.size());
    }
}

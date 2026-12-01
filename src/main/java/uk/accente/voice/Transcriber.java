package uk.accente.voice;

/**
 * Speech to text: a recording in, the words out.
 *
 * An interface, so the company behind it can be swapped. Speech-to-text services differ most
 * on exactly this app's users: people speaking English with a foreign accent.
 */
public interface Transcriber {

    /**
     * @param audio       the recording, as the browser made it
     * @param contentType its format label, e.g. "audio/webm". May be null.
     * @return the words, or an empty string if no speech was found
     */
    String transcribe(byte[] audio, String contentType);
}

package uk.accente.voice;

/**
 * A piece of sound: the raw bytes, and the label saying what format they are in
 * ("audio/mpeg" for MP3, "audio/wav" for WAV). The browser needs the label to know how to play it.
 */
public record Audio(byte[] bytes, String contentType) {
}

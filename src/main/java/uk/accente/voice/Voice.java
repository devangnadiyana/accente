package uk.accente.voice;

/**
 * Text to speech: a line of text in, sound out.
 *
 * An interface, for the same reason as ChatModel. Today the real voice is ElevenLabsVoice with a
 * stock voice. When a local speaker's cloned voice is ready, or a different company is cheaper,
 * that is one new class implementing this interface, and nothing else in the app changes.
 */
public interface Voice {

    /**
     * @param text    the line to speak
     * @param voiceId which voice to use. The meaning belongs to the provider (an ElevenLabs voice id).
     * @param speed   1.0 is normal, below 1.0 is slower
     */
    Audio say(String text, String voiceId, double speed);
}

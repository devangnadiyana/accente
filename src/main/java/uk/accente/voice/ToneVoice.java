package uk.accente.voice;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * The stand-in Voice: a row of beeps about as long as the sentence would take to say.
 * Used when accente.offline=true, so the whole voice loop can be built and tested for free.
 *
 * A sound file is a list of numbers: here 16,000 of them for every second, 16 bits each,
 * one channel. A WAV file is those numbers with a 44-byte label on the front.
 */
public class ToneVoice implements Voice {

    private static final int SAMPLES_PER_SECOND = 16000;

    @Override
    public Audio say(String text, String voiceId, double speed) {
        // About 0.06 seconds per character, never shorter than 0.4 s or longer than 6 s.
        double pace = speed <= 0 ? 1.0 : speed;
        double seconds = Math.min(6.0, Math.max(0.4, 0.06 * text.length() / pace));
        int samples = (int) (seconds * SAMPLES_PER_SECOND);
        int dataBytes = samples * 2; // each sample is one 16-bit number = 2 bytes

        // ByteBuffer writes numbers into a byte array. WAV wants the small end of each number first.
        ByteBuffer wav = ByteBuffer.allocate(44 + dataBytes).order(ByteOrder.LITTLE_ENDIAN);
        wav.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + dataBytes).put("WAVE".getBytes(StandardCharsets.US_ASCII));
        wav.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16)       // the format block is 16 bytes long
                .putShort((short) 1)                // 1 = plain, uncompressed numbers
                .putShort((short) 1)                // 1 channel (mono)
                .putInt(SAMPLES_PER_SECOND)
                .putInt(SAMPLES_PER_SECOND * 2)     // bytes per second
                .putShort((short) 2)                // bytes per sample
                .putShort((short) 16);              // bits per sample
        wav.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(dataBytes);

        for (int i = 0; i < samples; i++) {
            double t = (double) i / SAMPLES_PER_SECOND;
            // A 180 Hz hum, switched on and off four times a second so it sounds like syllables.
            double on = Math.sin(2 * Math.PI * 4.0 * t) > 0 ? 1.0 : 0.0;
            wav.putShort((short) (Math.sin(2 * Math.PI * 180.0 * t) * on * 6000));
        }
        return new Audio(wav.array(), "audio/wav");
    }
}

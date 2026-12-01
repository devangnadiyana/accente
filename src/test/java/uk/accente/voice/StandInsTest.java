package uk.accente.voice;

import org.junit.jupiter.api.Test;
import uk.accente.conversation.Message;
import uk.accente.llm.ScriptedChat;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The offline stand-ins: the beeping voice, the scripted listener and the scripted character. */
class StandInsTest {

    @Test
    void theToneVoiceMakesAValidWavFile() {
        Audio audio = new ToneVoice().say("Bed three, pal", "any-voice", 1.0);
        assertEquals("audio/wav", audio.contentType());
        byte[] wav = audio.bytes();
        assertTrue(wav.length > 44, "a WAV file is more than its 44-byte label");
        // the first four bytes of every WAV file spell RIFF, and bytes 8 to 11 spell WAVE
        assertEquals("RIFF", new String(wav, 0, 4));
        assertEquals("WAVE", new String(wav, 8, 4));
        assertEquals(0, (wav.length - 44) % 2, "16-bit sound must be a whole number of 2-byte samples");
    }

    @Test
    void aSlowerVoiceMakesALongerSound() {
        ToneVoice voice = new ToneVoice();
        String line = "Ah'm away tae get the messages at ma break.";
        assertTrue(voice.say(line, "v", 0.7).bytes().length > voice.say(line, "v", 1.2).bytes().length);
    }

    @Test
    void thePretendEarGivesTheSameWordsForTheSameRecording() {
        ScriptedTranscriber ear = new ScriptedTranscriber();
        assertEquals("", ear.transcribe(new byte[0], "audio/webm"));
        assertEquals("Sorry, could you say that again?", ear.transcribe(new byte[1], "audio/webm"));
        assertEquals("Hello, nice to meet you.", ear.transcribe(new byte[3], null));
        assertEquals(ear.transcribe(new byte[5], "audio/webm"), ear.transcribe(new byte[5], "audio/webm"));
    }

    @Test
    void theScriptedCharacterWalksThroughItsLinesAndWrapsRound() {
        ScriptedChat chat = new ScriptedChat();
        String geordie = "You are Johnny Dogs, a taxi driver in Newcastle.";

        String first = chat.complete(geordie, List.of(new Message("c", "user", "Hello")), 300);
        assertEquals("Alreet pet? Where ye gannin the day?", first);

        String second = chat.complete(geordie, List.of(
                new Message("c", "user", "Hello"),
                new Message("c", "assistant", first),
                new Message("c", "user", "Jesmond please")), 300);
        assertEquals("Why aye, I'll have ye there in ten minutes, nee bother.", second);

        // a character from a city with no script still says something
        assertTrue(chat.complete("You are Terry, in London.", List.of(), 300).length() > 0);
    }
}

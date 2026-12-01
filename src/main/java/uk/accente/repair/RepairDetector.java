package uk.accente.repair;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import uk.accente.text.Words;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Decides whether the learner just asked for a repeat ("sorry?", "can you say that again").
 * Linguists call that a "repair request", which is where the class gets its name.
 *
 * The phrases live in src/main/resources/Sorry.txt, in two lists:
 *
 *   [whole]     the learner's WHOLE message must equal the phrase.
 *               "sorry" is in this list, so "sorry" counts and "sorry, no pasta" does not.
 *   [anywhere]  the phrase counts wherever it appears in a longer message.
 *               "say that again" is in this list, so "wait, could you say that again please" counts.
 *
 * Capitals and punctuation are ignored (see Words), so one line in the file covers
 * "Sorry?", "sorry" and "SORRY!". That matters for voice: the speech-to-text service decides
 * the punctuation, not the learner.
 */
@Service
public class RepairDetector {

    // A Set answers "is this exact phrase in here?" straight away, however long the list gets.
    private final Set<String> whole = new HashSet<>();
    // Each phrase is kept as its words, ready for Words.contains.
    private final List<List<String>> anywhere = new ArrayList<>();

    public RepairDetector() throws IOException {
        ClassPathResource file = new ClassPathResource("Sorry.txt");
        boolean anywhereSection = false;
        try (var reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue; // a blank line or a comment: skip it
                }
                if (trimmed.equals("[whole]")) {
                    anywhereSection = false;
                    continue;
                }
                if (trimmed.equals("[anywhere]")) {
                    anywhereSection = true;
                    continue;
                }
                List<String> words = Words.of(trimmed);
                if (words.isEmpty()) {
                    continue;
                }
                if (anywhereSection) {
                    anywhere.add(words);
                } else {
                    whole.add(Words.join(words));
                }
            }
        }
    }

    public boolean isRepair(String text) {
        List<String> words = Words.of(text);
        if (words.isEmpty()) {
            return false;
        }
        if (whole.contains(Words.join(words))) {
            return true;
        }
        for (List<String> phrase : anywhere) {
            if (Words.contains(words, phrase)) {
                return true;
            }
        }
        return false;
    }

    /** How many phrases were loaded. Used by a test to prove the file was read. */
    public int size() {
        return whole.size() + anywhere.size();
    }
}

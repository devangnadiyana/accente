package uk.accente.check;

import org.springframework.stereotype.Service;
import uk.accente.text.Words;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Marks a listening answer: how much of what was said did the learner type?
 *
 * The learner hears a clip and types what they understood. Their words are compared with two
 * references and keep the better mark:
 *
 *   said    the dialect line      "Ah'm away tae get the messages"
 *   plain   its plain English     "I'm going to get the shopping"
 *
 * Scoring against both matters. Someone who types "she's going to get the shopping" understood
 * perfectly. The product measures understanding, not spelling Scots.
 *
 * The mark is word-level edit distance: the smallest number of words that must be added,
 * removed or swapped to turn the learner's answer into the reference.
 *
 *     score = 100 x (1 - distance / words in the reference), never below 0
 *
 * Speech recognition measures the same thing the other way round and calls it word error rate.
 */
@Service
public class Scorer {

    /** The mark, which reference won, and the reference words the learner did not get. */
    public record Score(int score, String bestAgainst, List<String> missed) {
    }

    // Written-out forms, so "can't" and "cannot" count as the same answer. Includes dialect forms.
    private static final Map<String, String> EXPANSIONS = Map.ofEntries(
            Map.entry("i'm", "i am"), Map.entry("ah'm", "i am"), Map.entry("aa'm", "i am"),
            Map.entry("you're", "you are"), Map.entry("ye're", "you are"),
            Map.entry("he's", "he is"), Map.entry("she's", "she is"), Map.entry("it's", "it is"),
            Map.entry("that's", "that is"), Map.entry("there's", "there is"), Map.entry("what's", "what is"),
            Map.entry("we're", "we are"), Map.entry("they're", "they are"),
            Map.entry("can't", "cannot"), Map.entry("cannae", "cannot"), Map.entry("cannit", "cannot"),
            Map.entry("don't", "do not"), Map.entry("dinnae", "do not"), Map.entry("divvn't", "do not"),
            Map.entry("didn't", "did not"), Map.entry("didnae", "did not"),
            Map.entry("won't", "will not"), Map.entry("willnae", "will not"), Map.entry("winnit", "will not"),
            Map.entry("isn't", "is not"), Map.entry("isnae", "is not"),
            Map.entry("wasn't", "was not"), Map.entry("wisnae", "was not"),
            Map.entry("i'll", "i will"), Map.entry("ah'll", "i will"), Map.entry("aa'll", "i will"),
            Map.entry("you'll", "you will"), Map.entry("ye'll", "you will"), Map.entry("we'll", "we will"),
            Map.entry("i've", "i have"), Map.entry("ah've", "i have"), Map.entry("you've", "you have"),
            Map.entry("d'ye", "do you"), Map.entry("d'you", "do you"));

    // Small words that are not worth telling the learner they missed.
    private static final Set<String> SMALL_WORDS = Set.of(
            "a", "an", "the", "and", "or", "to", "of", "is", "are", "am", "be", "it", "that", "this", "in", "on", "at");

    public Score score(String typed, String said, String plain) {
        List<String> answer = clean(typed);
        Score againstSaid = compare(answer, clean(said), "said");
        if (plain == null || plain.isBlank()) {
            return againstSaid;
        }
        Score againstPlain = compare(answer, clean(plain), "plain");
        return againstPlain.score() > againstSaid.score() ? againstPlain : againstSaid;
    }

    /** Words.of, then each short form written out: "Ah cannae" -> [ah, cannot]. */
    List<String> clean(String text) {
        List<String> words = new ArrayList<>();
        for (String word : Words.of(text)) {
            String full = EXPANSIONS.getOrDefault(word, word);
            for (String part : full.split(" ")) {
                words.add(part);
            }
        }
        return words;
    }

    /**
     * Edit distance between two lists of words, by filling in a table.
     *
     * table[i][j] = the fewest changes needed to turn the first j words of the answer into the
     * first i words of the reference. Each cell is worked out from three neighbours:
     *
     *   the cell above       + 1   a reference word the learner left out
     *   the cell to the left + 1   an extra word the learner added
     *   the cell diagonally  + 0 if the two words match, + 1 if one was swapped for another
     *
     * The bottom-right cell is the answer. This is the Levenshtein distance, done on words
     * instead of letters. The work grows with rows x columns.
     */
    private Score compare(List<String> answer, List<String> reference, String name) {
        int rows = reference.size();
        int columns = answer.size();
        if (rows == 0) {
            return new Score(0, name, List.of());
        }

        int[][] table = new int[rows + 1][columns + 1];
        for (int i = 0; i <= rows; i++) {
            table[i][0] = i; // nothing typed: every reference word is missing
        }
        for (int j = 0; j <= columns; j++) {
            table[0][j] = j; // nothing to match: every typed word is extra
        }
        for (int i = 1; i <= rows; i++) {
            for (int j = 1; j <= columns; j++) {
                int swap = table[i - 1][j - 1] + (reference.get(i - 1).equals(answer.get(j - 1)) ? 0 : 1);
                int leftOut = table[i - 1][j] + 1;
                int extra = table[i][j - 1] + 1;
                table[i][j] = Math.min(swap, Math.min(leftOut, extra));
            }
        }

        // The table gives the distance but not WHICH words were missed. To find out, walk back
        // from the bottom-right corner to the top-left, each time stepping to the neighbour the
        // cell's value came from. A diagonal step where the words are equal is a word they got.
        boolean[] got = new boolean[rows];
        int i = rows;
        int j = columns;
        while (i > 0 && j > 0) {
            boolean same = reference.get(i - 1).equals(answer.get(j - 1));
            if (same && table[i][j] == table[i - 1][j - 1]) {
                got[i - 1] = true;
                i--;
                j--;
            } else if (table[i][j] == table[i - 1][j - 1] + 1) {
                i--;
                j--;
            } else if (table[i][j] == table[i - 1][j] + 1) {
                i--;
            } else {
                j--;
            }
        }

        List<String> missed = new ArrayList<>();
        for (int k = 0; k < rows; k++) {
            String word = reference.get(k);
            if (!got[k] && !SMALL_WORDS.contains(word) && !missed.contains(word)) {
                missed.add(word);
            }
        }

        double accuracy = Math.max(0.0, 1.0 - (double) table[rows][columns] / rows);
        return new Score((int) Math.round(accuracy * 100), name, missed);
    }
}

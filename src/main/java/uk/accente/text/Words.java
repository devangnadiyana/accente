package uk.accente.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns a sentence into a clean list of words, and finds a phrase inside a sentence.
 *
 * Three parts of the app compare text: the repeat detector ("did they say sorry?"), the Atlas
 * ("does this line contain 'dinnae'?") and the scorer ("how much of the clip did they type?").
 * If each cleaned text in its own way they would disagree, so all three use this one class.
 */
public final class Words {

    // A word is a run of letters, digits or apostrophes. Everything else (spaces, commas,
    // question marks, hyphens) is a gap between words.
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}']+");

    private Words() {
        // Private constructor: nobody needs to make an object of this class.
    }

    /**
     * "Sorry, could you say that AGAIN?"  ->  [sorry, could, you, say, that, again]
     * "Ah'm away wi' ma pal"              ->  [ah'm, away, wi, ma, pal]
     *
     * Lower case, punctuation gone. An apostrophe inside a word stays (didn't, d'ye);
     * one at the edge goes (wi' -> wi, 'mon -> mon).
     */
    public static List<String> of(String text) {
        List<String> words = new ArrayList<>();
        if (text == null) {
            return words;
        }
        // Phones type a curly apostrophe. It is swapped for the plain one so both spellings of
        // "didn't" are equal. The curly marks are written as codes so no editor can change them.
        String lower = text.toLowerCase(Locale.ROOT)
                .replace('\u2019', '\'')
                .replace('\u2018', '\'');
        Matcher found = WORD.matcher(lower);
        while (found.find()) {
            String word = trimApostrophes(found.group());
            if (!word.isEmpty()) {
                words.add(word);
            }
        }
        return words;
    }

    /**
     * Is the phrase inside the sentence, as whole words, in order, side by side?
     *
     * [sorry, no, pasta] contains [no, pasta]   -> true
     * [i, understand]    contains [stand]       -> false, because "stand" is not a whole word here.
     *
     * String.contains looks at letters. This looks at whole words.
     */
    public static boolean contains(List<String> sentence, List<String> phrase) {
        if (phrase.isEmpty() || phrase.size() > sentence.size()) {
            return false;
        }
        for (int start = 0; start + phrase.size() <= sentence.size(); start++) {
            if (sentence.subList(start, start + phrase.size()).equals(phrase)) {
                return true;
            }
        }
        return false;
    }

    /** [say, that, again] -> "say that again" */
    public static String join(List<String> words) {
        return String.join(" ", words);
    }

    private static String trimApostrophes(String word) {
        int start = 0;
        int end = word.length();
        while (start < end && word.charAt(start) == '\'') {
            start++;
        }
        while (end > start && word.charAt(end - 1) == '\'') {
            end--;
        }
        return word.substring(start, end);
    }
}

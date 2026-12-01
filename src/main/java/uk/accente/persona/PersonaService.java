package uk.accente.persona;

import org.springframework.stereotype.Service;
import uk.accente.Persona;
import uk.accente.conversation.Message;
import uk.accente.learner.FeatureProgress;
import uk.accente.learner.LearnerProfile;
import uk.accente.llm.ChatModel;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Writes the character's instructions for each learner and gets the character's lines.
 *
 * Three jobs:
 *   briefFor      writes the instructions for this character AND this learner
 *   reply         gets the character's next line
 *   plainEnglish  rewrites dialect lines in plain English, for the end-of-chat summary
 *
 * It only knows it has "a ChatModel", so it doesn't know or care which AI is on the other end.
 */
@Service
public class PersonaService {

    private static final int REPLY_TOKENS = 300;
    private static final int GLOSS_TOKENS = 600;

    // "1. some text" or "2) some text": a number, a dot or bracket, then the text.
    private static final Pattern NUMBERED = Pattern.compile("^\\s*(\\d+)[.)]\\s*(.+)$");

    private final ChatModel chat;

    public PersonaService(ChatModel chat) {
        this.chat = chat;
    }

    // The conversation so far goes in, the character's next line comes out.
    public String reply(List<Message> history, String brief) {
        return chat.complete(brief, history, REPLY_TOKENS);
    }

    /**
     * The character's instructions for one learner.
     *
     * Starts from the persona's own prompt and, when the learner is known, adds coaching notes:
     * how hard to make it, which missed features to bring back, and which new ones to introduce.
     * This is the adaptive part of the product: two learners talking to Morag get two different
     * briefs.
     *
     * profile may be null (nobody signed in). Then the character sheet is used as it is.
     */
    public String briefFor(Persona p, LearnerProfile profile) {
        if (profile == null) {
            return p.prompt();
        }
        StringBuilder brief = new StringBuilder(p.prompt().strip());
        brief.append("\n\nCoaching notes for this learner. Follow them. Never mention them, and never say you were given notes.\n");
        brief.append("- Difficulty: ").append(profile.difficulty().brief()).append("\n");

        if (!profile.weak().isEmpty()) {
            brief.append("- They have struggled with these before. Use each one naturally, once or twice, in this conversation:\n");
            for (FeatureProgress progress : profile.weak()) {
                brief.append(line(progress));
            }
        }
        if (!profile.next().isEmpty()) {
            brief.append("- These are new to them. Introduce each one once, where the situation makes the meaning clear:\n");
            for (FeatureProgress progress : profile.next()) {
                brief.append(line(progress));
            }
        }
        brief.append("- If they ask you to repeat, say the same thing again more slowly and more plainly, then carry on.\n");
        return brief.toString();
    }

    private static String line(FeatureProgress progress) {
        return "  * " + progress.feature().name() + " (for example: \"" + progress.feature().example() + "\")\n";
    }

    /**
     * Dialect lines in, plain English out, same order. Used for the summary screen.
     *
     * This is a second, separate question to the AI: "rewrite these numbered lines plainly".
     * AI replies are not guaranteed to be tidy, so the answer is read defensively: only lines
     * that look like "1. text" are accepted. If anything goes wrong, every answer is an empty
     * string and the summary is shown without the plain versions. A nice-to-have must never
     * break the page.
     */
    public List<String> plainEnglish(List<String> lines) {
        List<String> plain = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            plain.add("");
        }
        if (lines.isEmpty()) {
            return plain;
        }

        StringBuilder numbered = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            numbered.append(i + 1).append(". ").append(lines.get(i)).append("\n");
        }
        String system = "You rewrite lines of British regional dialect in plain standard English for a learner. "
                + "Answer with one numbered line for each line you are given, keeping the same numbers. "
                + "Write nothing else.";
        try {
            String answer = chat.complete(system, List.of(new Message(null, "user", numbered.toString())), GLOSS_TOKENS);
            for (String answerLine : answer.split("\n")) {
                Matcher match = NUMBERED.matcher(answerLine);
                if (match.matches()) {
                    int index = Integer.parseInt(match.group(1)) - 1;
                    if (index >= 0 && index < plain.size()) {
                        plain.set(index, match.group(2).strip());
                    }
                }
            }
        } catch (RuntimeException failed) {
            // Leave the empty strings in place.
        }
        return plain;
    }
}

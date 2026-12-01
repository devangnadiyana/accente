package uk.accente.llm;

import uk.accente.conversation.Message;

import java.util.List;

/**
 * The stand-in ChatModel: replies from a fixed script. Used when accente.offline=true.
 *
 * With it the tests can run a whole conversation with no key and no internet and check exact
 * lines, and the front end can be built for free.
 *
 * It is not clever. It looks for "in Glasgow" or "in Newcastle" in the character's
 * instructions to pick a script, then walks through that script one line per turn.
 */
public class ScriptedChat implements ChatModel {

    private static final List<String> GLASGOW = List.of(
            "Awright pal, how ye daein? Ah'm Morag. Stick wi' me the day an' ye'll be fine, so ye will.",
            "See the wee man in bed four? He's been greetin' aw morning, says he cannae get a hold of his daughter.",
            "Ah'm away tae get the messages at ma break. D'ye want anythin' fae the shop?",
            "Mind an' write it in the notes, pal. Ah dinnae want it forgotten.",
            "Nae bother. Ye'll get the hang o' it, so ye will.");

    private static final List<String> NEWCASTLE = List.of(
            "Alreet pet? Where ye gannin the day?",
            "Why aye, I'll have ye there in ten minutes, nee bother.",
            "Divvn't worry aboot the traffic, it's canny quiet the neet.",
            "Howay man, ye cannit miss the match on Saturday!",
            "Giz a shout if ye want to stop for some scran, pet.");

    private static final List<String> ELSEWHERE = List.of(
            "Hello there. This is the offline script, so I only have a few lines.",
            "Right you are. Anything else you need?",
            "No problem at all. Take your time.");

    @Override
    public String complete(String system, List<Message> history, int maxTokens) {
        List<String> script = scriptFor(system);

        // How many lines the character has already said tells us which line comes next.
        int spoken = 0;
        for (Message message : history) {
            if (message.getRole().equals("assistant")) {
                spoken++;
            }
        }
        // Wraps round after the last line, so the script never runs out.
        return script.get(spoken % script.size());
    }

    private static List<String> scriptFor(String system) {
        String brief = system == null ? "" : system;
        // "in Glasgow", not just "Glasgow": the Edinburgh character's sheet says his accent is
        // "softer than Glasgow", and he should not be handed Morag's lines for that.
        if (brief.contains("in Glasgow")) {
            return GLASGOW;
        }
        if (brief.contains("in Newcastle")) {
            return NEWCASTLE;
        }
        return ELSEWHERE;
    }
}

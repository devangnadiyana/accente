package uk.accente.conversation;

import java.util.List;

/**
 * What comes back from one turn of a chat. Spring turns this record into the JSON reply.
 *
 * conversationId   send this back with the next line to stay in the same chat
 * speaker          the character's name ("Morag"), so the screen never has to guess
 * you              what the learner said (for voice: what was heard); null when the
 *                  character opened the chat and the learner has not spoken yet
 * reply            what the character said back
 * askedForRepeat   true if the learner's line was a "sorry?"
 * missedFeatures   if so, the names of the Atlas features in the line they missed
 * audioUrl         where the browser can fetch this reply as speech
 */
public record Turn(String conversationId, String speaker, String you, String reply,
                   boolean askedForRepeat, List<String> missedFeatures, String audioUrl) {
}

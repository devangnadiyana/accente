package uk.accente.llm;

import uk.accente.conversation.Message;

import java.util.List;

/**
 * Something that can continue a conversation. The rest of the app talks to this, never to
 * Anthropic directly.
 *
 *   AnthropicChat   the real one
 *   ScriptedChat    a stand-in with fixed lines: no key, no cost, the same answer every time
 *
 * ProviderConfig picks which one runs. That is how the tests run with no key, and it means
 * changing AI company is one new class.
 */
public interface ChatModel {

    /**
     * @param system    the character's instructions (who they are, how they speak)
     * @param history   the conversation so far, oldest first, ending with the learner's new line
     * @param maxTokens the longest reply allowed. A token is roughly three-quarters of a word.
     * @return what the character says next
     */
    String complete(String system, List<Message> history, int maxTokens);
}

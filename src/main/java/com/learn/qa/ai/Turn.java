package com.learn.qa.ai;

import java.util.List;

/**
 * One message in the conversation. The full list of turns IS the model's memory:
 * it is resent on every call, because the model remembers nothing between calls.
 */
public record Turn(Role role, List<ContentBlock> content) {

    public enum Role { USER, ASSISTANT }

    public static Turn user(String text) {
        return new Turn(Role.USER, List.of(new ContentBlock.Text(text)));
    }

    /** Total characters in this turn: a rough stand-in for tokens (what you pay for). */
    public int size() {
        return content.stream().mapToInt(Turn::sizeOf).sum();
    }

    // Java 17: instanceof patterns (pattern-matching switch needs Java 21; this project targets 17)
    private static int sizeOf(ContentBlock b) {
        if (b instanceof ContentBlock.Text t) {
            return t.text().length();
        }
        if (b instanceof ContentBlock.ToolUse u) {
            return u.name().length() + u.input().toString().length();
        }
        return ((ContentBlock.ToolResult) b).content().length();
    }
}

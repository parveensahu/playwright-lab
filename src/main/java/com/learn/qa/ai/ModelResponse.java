package com.learn.qa.ai;

import java.util.List;

/**
 * What the model sends back. stopReason tells the loop what to do next:
 *   TOOL_USE -> run the requested tools and call the model again
 *   END_TURN -> the model is done; print its answer
 */
public record ModelResponse(StopReason stopReason, List<ContentBlock> content) {

    public enum StopReason { TOOL_USE, END_TURN }

    public List<ContentBlock.ToolUse> toolUses() {
        return content.stream()
                .filter(ContentBlock.ToolUse.class::isInstance)
                .map(ContentBlock.ToolUse.class::cast)
                .toList();
    }

    public String text() {
        return String.join("\n", content.stream()
                .filter(ContentBlock.Text.class::isInstance)
                .map(b -> ((ContentBlock.Text) b).text())
                .toList());
    }
}

package com.learn.qa.ai;

import java.util.Map;

/**
 * The three kinds of content that travel between our code and the model.
 * Mirrors the Anthropic Messages API: text, tool_use (model -> us), tool_result (us -> model).
 */
public sealed interface ContentBlock {

    /** Plain text: the user's request, or the model's answer. */
    record Text(String text) implements ContentBlock { }

    /**
     * The model ASKS us to run a tool. It is only a request (data); the model never runs anything.
     * The id ties the later result back to this request.
     */
    record ToolUse(String id, String name, Map<String, Object> input) implements ContentBlock { }

    /** Our answer to a ToolUse. isError=true tells the model the tool failed, so it can recover. */
    record ToolResult(String toolUseId, String content, boolean isError) implements ContentBlock { }
}

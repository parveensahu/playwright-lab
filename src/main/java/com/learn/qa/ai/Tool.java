package com.learn.qa.ai;

import java.util.Map;

/**
 * Something the agent can do in the real world. The model only sees name + description + inputSchema
 * (that IS part of the prompt: a vague description makes the model misuse the tool).
 * execute() is OUR code; this is where permissions and safety checks live.
 */
public interface Tool {

    String name();

    String description();

    /** JSON Schema of the input, e.g. {"type":"object","properties":{"issue_key":{"type":"string"}},"required":[...]} */
    Map<String, Object> inputSchema();

    /** Runs the tool. Throw on failure: the agent loop turns the exception into an is_error tool_result. */
    String execute(Map<String, Object> input) throws Exception;
}

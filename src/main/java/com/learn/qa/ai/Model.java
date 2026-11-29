package com.learn.qa.ai;

import java.util.List;

/**
 * The LLM, seen from our code: give it the system prompt, the tool list and the WHOLE history;
 * get back one response. FakeModel implements this today; a real Anthropic client can replace it
 * later without changing the agent loop.
 */
public interface Model {

    ModelResponse send(String system, List<Tool> tools, List<Turn> history);
}

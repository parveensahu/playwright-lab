package com.learn.qa.ai;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Step 14: the agent loop, written by hand.
 *
 *   history = [user request]
 *   loop:
 *     response = model.send(system, tools, WHOLE history)      <- the model has no memory; history is its memory
 *     history += response                                        <- keep the assistant turn
 *     if response.stopReason == END_TURN: return the answer
 *     run EVERY requested tool (errors become is_error results, never crashes)
 *     history += ONE user turn containing ALL tool results
 *
 * The model never touches Jira or the disk: it only asks. This class decides what actually runs.
 *
 * Run: mvn -q compile exec:java -Dexec.mainClass=com.learn.qa.ai.StoryReaderAgent -Dexec.args="KAN-4"
 */
public class StoryReaderAgent {

    static final String SYSTEM_PROMPT = """
            You are a QA analyst. Read the Jira story with the get_jira_issue tool.
            Output its acceptance criteria as a numbered list, then save the normalised story with save_file
            to ai/stories/<KEY>.json using the format in ai/README.md. Never invent acceptance criteria.""";

    private final Model model;
    private final Map<String, Tool> tools = new LinkedHashMap<>();
    private final int maxTurns;
    private final PrintStream log;

    public StoryReaderAgent(Model model, List<Tool> tools, int maxTurns, PrintStream log) {
        this.model = model;
        tools.forEach(t -> this.tools.put(t.name(), t));
        this.maxTurns = maxTurns;
        this.log = log;
    }

    public String run(String task) {
        List<Turn> history = new ArrayList<>();
        history.add(Turn.user(task));
        log.println("USER: " + task);

        for (int call = 1; call <= maxTurns; call++) {
            int chars = history.stream().mapToInt(Turn::size).sum();
            log.printf("%n── model call #%d: sending %d turns (%,d chars of history) ──%n", call, history.size(), chars);

            ModelResponse response = model.send(SYSTEM_PROMPT, List.copyOf(tools.values()), List.copyOf(history));
            history.add(new Turn(Turn.Role.ASSISTANT, response.content()));
            if (!response.text().isBlank()) {
                log.println("MODEL says: " + response.text());
            }

            if (response.stopReason() == ModelResponse.StopReason.END_TURN) {
                log.println("MODEL stop_reason=end_turn -> done");
                return response.text();
            }

            log.println("MODEL stop_reason=tool_use -> " + response.toolUses().size() + " tool request(s)");
            List<ContentBlock> results = new ArrayList<>();
            for (ContentBlock.ToolUse use : response.toolUses()) {
                results.add(runTool(use));
            }
            history.add(new Turn(Turn.Role.USER, results));   // ALL results in ONE message
        }
        // Safety net: a model that keeps asking for tools forever would burn time and money.
        throw new IllegalStateException("Agent stopped after " + maxTurns + " model calls without finishing");
    }

    private ContentBlock.ToolResult runTool(ContentBlock.ToolUse use) {
        log.println("  TOOL " + use.name() + " " + preview(use.input().toString()));
        Tool tool = tools.get(use.name());
        if (tool == null) {
            return error(use, "Unknown tool '" + use.name() + "'. Available: " + tools.keySet());
        }
        try {
            String output = tool.execute(use.input());
            log.println("  RESULT ok: " + preview(output));
            return new ContentBlock.ToolResult(use.id(), output, false);
        } catch (Exception e) {
            // Don't crash: tell the model what went wrong so it can recover (or explain) instead.
            return error(use, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private ContentBlock.ToolResult error(ContentBlock.ToolUse use, String message) {
        log.println("  RESULT is_error=true: " + message);
        return new ContentBlock.ToolResult(use.id(), message, true);
    }

    private static String preview(String s) {
        String one = s.replace('\n', ' ');
        return one.length() > 140 ? one.substring(0, 140) + "…" : one;
    }

    public static void main(String[] args) throws Exception {
        String key = args.length > 0 ? args[0] : "KAN-4";
        JiraClient jira = new JiraClient();
        System.out.println("Jira credentials OK, signed in as: " + jira.whoAmI() + "\n");

        StoryReaderAgent agent = new StoryReaderAgent(
                new FakeModel(),                                         // swap for a real Claude client later
                List.of(new GetJiraIssueTool(jira), new SaveFileTool()),
                10,
                System.out);
        String answer = agent.run("Analyse story " + key);
        System.out.println("\n================ FINAL ANSWER ================\n" + answer);
    }
}

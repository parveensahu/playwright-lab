package com.learn.qa.ai;

import com.fasterxml.jackson.databind.node.ObjectNode;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Unit tests for the hand-written agent loop. No network, no browser, no API key:
 * the model and tools are stubs, which is exactly why the Model/Tool interfaces exist.
 * Run: mvn test -Dtest=StoryReaderAgentTest
 */
public class StoryReaderAgentTest {

    private static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    @Test(description = "A failing tool becomes an is_error result; the agent explains instead of crashing or guessing")
    public void toolErrorIsReturnedToModelNotThrown() {
        Tool brokenJira = stubTool("get_jira_issue", input -> {
            throw new IOException("Jira GET /rest/api/3/issue/KAN-999 -> HTTP 404 (no such issue)");
        });
        StoryReaderAgent agent = new StoryReaderAgent(new FakeModel(), List.of(brokenJira), 5, QUIET);

        String answer = agent.run("Analyse story KAN-999");

        Assert.assertTrue(answer.contains("HTTP 404"), "the model should see and report the real error: " + answer);
        Assert.assertTrue(answer.contains("won't guess"), "the model should refuse to invent ACs: " + answer);
    }

    @Test(description = "All tool results of one model turn go back in ONE user message")
    public void allToolResultsGoBackInOneMessage() {
        List<Integer> resultsSeen = new ArrayList<>();
        Model twoToolsAtOnce = (system, tools, history) -> {
            Turn last = history.get(history.size() - 1);
            if (last.role() == Turn.Role.USER && last.content().get(0) instanceof ContentBlock.Text) {
                return new ModelResponse(ModelResponse.StopReason.TOOL_USE, List.of(
                        new ContentBlock.ToolUse("a", "echo", Map.of("v", 1)),
                        new ContentBlock.ToolUse("b", "echo", Map.of("v", 2))));
            }
            resultsSeen.add(last.content().size());
            return new ModelResponse(ModelResponse.StopReason.END_TURN, List.of(new ContentBlock.Text("done")));
        };
        StoryReaderAgent agent = new StoryReaderAgent(twoToolsAtOnce,
                List.of(stubTool("echo", input -> "ok " + input.get("v"))), 5, QUIET);

        agent.run("go");

        Assert.assertEquals(resultsSeen, List.of(2), "both tool_results must arrive together in one message");
    }

    @Test(description = "A model that never stops asking for tools is cut off by maxTurns",
          expectedExceptions = IllegalStateException.class,
          expectedExceptionsMessageRegExp = ".*after 3 model calls.*")
    public void loopStopsAtMaxTurns() {
        Model neverDone = (system, tools, history) -> new ModelResponse(ModelResponse.StopReason.TOOL_USE,
                List.of(new ContentBlock.ToolUse("x" + history.size(), "echo", Map.of())));
        new StoryReaderAgent(neverDone, List.of(stubTool("echo", input -> "ok")), 3, QUIET).run("loop forever");
    }

    @Test(description = "An unknown tool name is an is_error result, not an exception")
    public void unknownToolIsReportedToModel() {
        List<String> errors = new ArrayList<>();
        Model asksForMissingTool = (system, tools, history) -> {
            Turn last = history.get(history.size() - 1);
            if (last.content().get(0) instanceof ContentBlock.ToolResult r) {
                if (r.isError()) {
                    errors.add(r.content());
                }
                return new ModelResponse(ModelResponse.StopReason.END_TURN, List.of(new ContentBlock.Text("ok")));
            }
            return new ModelResponse(ModelResponse.StopReason.TOOL_USE,
                    List.of(new ContentBlock.ToolUse("t1", "delete_everything", Map.of())));
        };
        new StoryReaderAgent(asksForMissingTool, List.of(), 5, QUIET).run("try something");

        Assert.assertEquals(errors.size(), 1);
        Assert.assertTrue(errors.get(0).contains("Unknown tool 'delete_everything'"));
    }

    @Test(description = "save_file refuses any path that escapes ai/")
    public void saveFileIsSandboxedToAiFolder() {
        SaveFileTool save = new SaveFileTool();
        for (String evil : List.of("pom.xml", "ai/../pom.xml", "/etc/passwd", "src/main/java/Evil.java", "../outside.txt")) {
            Assert.assertThrows(SecurityException.class, () -> save.execute(Map.of("path", evil, "content", "x")));
        }
    }

    @Test(description = "Without an issue key, the model asks for one and calls no tools")
    public void noIssueKeyMeansNoToolCalls() {
        List<String> calls = new ArrayList<>();
        Tool spy = stubTool("get_jira_issue", input -> {
            calls.add("called");
            return "{}";
        });
        String answer = new StoryReaderAgent(new FakeModel(), List.of(spy), 5, QUIET).run("hello there");

        Assert.assertTrue(calls.isEmpty(), "no tool should run");
        Assert.assertTrue(answer.contains("which Jira issue"), answer);
    }

    @Test(description = "One-line ACs (KAN-5..7 style) are split into given/when/then")
    public void parsesOneLineAcceptanceCriteria() {
        List<ObjectNode> acs = FakeModel.extractAcceptanceCriteria("""
                As a shopper I can sort products.
                Acceptance criteria
                AC1: Given I am on the products page, When I sort by "Price (low to high)", Then products are ascending.
                AC2: Given I am on the products page, When I sort by "Price (high to low)", Then products are descending.""");

        Assert.assertEquals(acs.size(), 2);
        Assert.assertEquals(acs.get(1).path("id").asText(), "AC2");
        Assert.assertEquals(acs.get(1).path("given").asText(), "I am on the products page");
        Assert.assertEquals(acs.get(1).path("then").asText(), "products are descending.");
    }

    // ------------------------------------------------------------------ helpers

    interface ToolBody {
        String run(Map<String, Object> input) throws Exception;
    }

    private static Tool stubTool(String name, ToolBody body) {
        return new Tool() {
            public String name() { return name; }
            public String description() { return "stub " + name; }
            public Map<String, Object> inputSchema() { return Map.of("type", "object"); }
            public String execute(Map<String, Object> input) throws Exception { return body.run(input); }
        };
    }
}

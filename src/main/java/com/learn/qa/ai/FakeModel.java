package com.learn.qa.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A scripted stand-in for Claude, so the agent loop can be built and tested without an API key.
 *
 * It behaves like a well-behaved model would for this task:
 *   turn 1: sees the user's request        -> asks for get_jira_issue(key)
 *   turn 2: sees the issue JSON             -> extracts acceptance criteria, asks for save_file(ai/stories/KEY.json)
 *   turn 3: sees "Saved ..."                -> answers with the numbered AC list (END_TURN)
 *   any turn: sees a tool error             -> explains the problem instead of guessing (END_TURN)
 *
 * What a REAL model adds: it reads any wording (not just "AC1 ... Given ... When ... Then"), decides
 * on its own which tool to call, and can recover creatively from errors. The loop around it is identical.
 */
public class FakeModel implements Model {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Pattern ISSUE_KEY = Pattern.compile("\\b[A-Z][A-Z0-9]+-\\d+\\b");
    private static final Pattern AC_START = Pattern.compile("^AC\\s*(\\d+)\\s*[:\\-–—]?\\s*(.*)$");
    private static final Pattern GWT = Pattern.compile(
            "(?is)^(.*?)\\bgiven\\b\\s*(.*?)\\s*,?\\s*\\bwhen\\b\\s*(.*?)\\s*,?\\s*\\bthen\\b\\s*(.*)$");
    private static final List<String> SECTION_HEADERS =
            List.of("test data", "definition of done", "business requirement", "story", "notes");

    private final Map<String, String> issuedToolCalls = new HashMap<>();   // tool_use id -> tool name
    private int idCounter;
    private String lastAnswer;

    @Override
    public ModelResponse send(String system, List<Tool> tools, List<Turn> history) {
        Turn last = history.get(history.size() - 1);
        List<ContentBlock.ToolResult> results = last.content().stream()
                .filter(ContentBlock.ToolResult.class::isInstance)
                .map(ContentBlock.ToolResult.class::cast)
                .toList();

        // Turn 1: no tool results yet -> we need the story.
        if (results.isEmpty()) {
            String request = ((ContentBlock.Text) last.content().get(0)).text();
            Matcher key = ISSUE_KEY.matcher(request);
            if (!key.find()) {
                return answer("Please tell me which Jira issue to analyse, e.g. \"Analyse story KAN-4\".");
            }
            return callTool("I need the story's details first.", "get_jira_issue", Map.of("issue_key", key.group()));
        }

        ContentBlock.ToolResult result = results.get(0);
        String toolName = issuedToolCalls.getOrDefault(result.toolUseId(), "?");

        if (result.isError()) {
            return answer("I could not complete the task: the tool '" + toolName + "' failed with: "
                    + result.content() + "\nI won't guess the acceptance criteria. Please fix the problem and retry.");
        }

        if (toolName.equals("get_jira_issue")) {
            return afterReadingIssue(result.content(), tools);
        }

        // save_file succeeded: give the final answer prepared earlier.
        return answer(lastAnswer + "\n\n" + result.content());
    }

    private ModelResponse afterReadingIssue(String issueJson, List<Tool> tools) {
        try {
            JsonNode issue = JSON.readTree(issueJson);
            List<ObjectNode> acs = extractAcceptanceCriteria(issue.path("description").asText());
            if (acs.isEmpty()) {
                return answer(issue.path("key").asText() + " has no acceptance criteria in the expected "
                        + "\"AC1 ... Given ... When ... Then\" form. Ask the product owner to add them.");
            }

            StringBuilder list = new StringBuilder("Acceptance criteria of " + issue.path("key").asText()
                    + " (" + issue.path("summary").asText() + "):\n");
            for (int i = 0; i < acs.size(); i++) {
                ObjectNode ac = acs.get(i);
                list.append(i + 1).append(". ").append(ac.path("id").asText())
                    .append(ac.path("title").asText().isBlank() ? "" : " " + ac.path("title").asText())
                    .append(": Given ").append(ac.path("given").asText())
                    .append(" | When ").append(ac.path("when").asText())
                    .append(" | Then ").append(ac.path("then").asText()).append('\n');
            }
            lastAnswer = list.toString().strip();

            boolean canSave = tools.stream().anyMatch(t -> t.name().equals("save_file"));
            if (!canSave) {
                return answer(lastAnswer);
            }
            String key = issue.path("key").asText();
            return callTool("I'll save the normalised story for the next agent.", "save_file",
                    Map.of("path", "ai/stories/" + key + ".json", "content", storyJson(issue, acs)));
        } catch (Exception e) {
            return answer("The issue data was not valid JSON: " + e.getMessage());
        }
    }

    /** Groups description lines into ACs: a line "AC<n> ..." starts one, following lines belong to it. */
    static List<ObjectNode> extractAcceptanceCriteria(String description) {
        List<ObjectNode> acs = new ArrayList<>();
        String id = null;
        StringBuilder body = new StringBuilder();
        for (String raw : (description + "\nEND").split("\n")) {
            String line = raw.strip();
            Matcher start = AC_START.matcher(line);
            boolean header = SECTION_HEADERS.contains(line.toLowerCase()) || line.equals("END");
            if (start.matches() || header) {
                if (id != null) {
                    acs.add(toAc(id, body.toString()));
                }
                id = start.matches() ? "AC" + start.group(1) : null;
                body.setLength(0);
                if (start.matches()) {
                    body.append(start.group(2));
                }
            } else if (id != null && !line.isEmpty()) {
                body.append(' ').append(line);
            }
        }
        return acs;
    }

    private static ObjectNode toAc(String id, String text) {
        ObjectNode ac = JSON.createObjectNode();
        ac.put("id", id);
        Matcher m = GWT.matcher(text.strip());
        if (m.matches()) {
            ac.put("title", m.group(1).strip());
            ac.put("given", m.group(2).strip());
            ac.put("when", m.group(3).strip());
            ac.put("then", m.group(4).strip());
        } else {
            ac.put("title", "");
            ac.put("given", "");
            ac.put("when", "");
            ac.put("then", text.strip());   // not in Given/When/Then form: keep the text, don't invent structure
        }
        return ac;
    }

    /** The ai/stories/<KEY>.json contract from ai/README.md. */
    private static String storyJson(JsonNode issue, List<ObjectNode> acs) throws Exception {
        ObjectNode story = JSON.createObjectNode();
        story.put("key", issue.path("key").asText());
        story.put("summary", issue.path("summary").asText());
        story.put("description", issue.path("description").asText());
        ArrayNode list = story.putArray("acceptanceCriteria");
        acs.forEach(list::add);
        story.set("linkedIssues", issue.path("linkedIssues"));
        story.put("fetchedAt", Instant.now().toString());
        return JSON.writerWithDefaultPrettyPrinter().writeValueAsString(story);
    }

    private ModelResponse callTool(String thought, String tool, Map<String, Object> input) {
        String id = "toolu_fake_" + (++idCounter);
        issuedToolCalls.put(id, tool);
        return new ModelResponse(ModelResponse.StopReason.TOOL_USE,
                List.of(new ContentBlock.Text(thought), new ContentBlock.ToolUse(id, tool, input)));
    }

    private static ModelResponse answer(String text) {
        return new ModelResponse(ModelResponse.StopReason.END_TURN, List.of(new ContentBlock.Text(text)));
    }
}

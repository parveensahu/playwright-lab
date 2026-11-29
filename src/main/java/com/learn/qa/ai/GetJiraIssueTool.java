package com.learn.qa.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Map;

/** Tool: fetch one Jira issue. Read-only by design: the agent cannot change Jira through it. */
public class GetJiraIssueTool implements Tool {

    private static final ObjectMapper JSON = new ObjectMapper();
    private final JiraClient jira;

    public GetJiraIssueTool(JiraClient jira) {
        this.jira = jira;
    }

    @Override
    public String name() {
        return "get_jira_issue";
    }

    @Override
    public String description() {
        return "Fetch a Jira issue (summary, status, type, plain-text description with acceptance criteria) by key, e.g. KAN-4";
    }

    @Override
    public Map<String, Object> inputSchema() {
        return Map.of(
                "type", "object",
                "properties", Map.of("issue_key", Map.of("type", "string", "description", "Jira key like KAN-4")),
                "required", List.of("issue_key"));
    }

    /** Returns a SMALL JSON (not Jira's huge raw payload): every character sent to a model costs tokens. */
    @Override
    public String execute(Map<String, Object> input) throws Exception {
        Object key = input.get("issue_key");
        if (key == null) {
            throw new IllegalArgumentException("missing required input 'issue_key'");
        }
        JsonNode issue = jira.getIssue(key.toString().trim());
        JsonNode f = issue.path("fields");

        ObjectNode out = JSON.createObjectNode();
        out.put("key", issue.path("key").asText());
        out.put("summary", f.path("summary").asText());
        out.put("type", f.path("issuetype").path("name").asText());
        out.put("status", f.path("status").path("name").asText());
        out.put("description", JiraClient.adfToText(f.path("description")).strip());
        var links = out.putArray("linkedIssues");
        for (JsonNode link : f.path("issuelinks")) {
            JsonNode other = link.has("outwardIssue") ? link.path("outwardIssue") : link.path("inwardIssue");
            links.add(other.path("key").asText());
        }
        return JSON.writeValueAsString(out);
    }
}

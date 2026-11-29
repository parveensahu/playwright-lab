package com.learn.qa.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.learn.qa.config.ConfigReader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Minimal Jira Cloud REST client. Read methods are used by agents' tools; write methods
 * (createIssue, addComment, updateLabels, linkIssues) are used ONLY by JiraReporter after human approval.
 * Credentials come from ConfigReader, i.e. env vars JIRA_BASE_URL, JIRA_EMAIL, JIRA_API_TOKEN (Step 3 precedence).
 * Never put the token in config.properties: that file is committed.
 */
public class JiraClient {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    private final String baseUrl;
    private final String authHeader;

    public JiraClient() {
        this.baseUrl = ConfigReader.get("jiraBaseUrl").replaceAll("/+$", "");
        String credentials = ConfigReader.get("jiraEmail") + ":" + ConfigReader.get("jiraApiToken");
        this.authHeader = "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Proves the credentials work before trusting any other answer.
     * (Lesson from Step 13: an unauthenticated search returns 200 with ZERO issues, not an error.)
     */
    public String whoAmI() throws IOException, InterruptedException {
        JsonNode me = get("/rest/api/3/myself");
        return me.path("displayName").asText();
    }

    /** Returns the raw issue JSON (summary, status, issue type, description, links). */
    public JsonNode getIssue(String key) throws IOException, InterruptedException {
        if (!key.matches("[A-Z][A-Z0-9]+-\\d+")) {
            throw new IllegalArgumentException("Not a Jira issue key: '" + key + "' (expected e.g. KAN-4)");
        }
        return get("/rest/api/3/issue/" + key + "?fields=summary,status,issuetype,description,issuelinks");
    }

    /** Issue type names available in a project, e.g. [Epic, Subtask, Task, Story]. */
    public List<String> issueTypeNames(String projectKey) throws IOException, InterruptedException {
        List<String> names = new ArrayList<>();
        get("/rest/api/3/issue/createmeta/" + projectKey + "/issuetypes").path("issueTypes")
                .forEach(t -> names.add(t.path("name").asText()));
        return names;
    }

    /** Open issues in a project carrying a label (used to avoid filing duplicate bugs). */
    public JsonNode searchByLabel(String projectKey, String label) throws IOException, InterruptedException {
        ObjectNode body = JSON.createObjectNode();
        body.put("jql", "project = " + projectKey + " AND labels = \"" + label + "\" AND statusCategory != Done");
        body.putArray("fields").add("summary").add("status");
        return send("POST", "/rest/api/3/search/jql", body);
    }

    // ------------------------------------------------------------------ WRITE operations
    // Only JiraReporter uses these, and only after a human approved the defects at gate 2.

    /** Creates an issue and returns its key (e.g. "KAN-8"). */
    public String createIssue(String projectKey, String issueType, String summary,
                              List<String> descriptionLines, List<String> labels) throws IOException, InterruptedException {
        ObjectNode fields = JSON.createObjectNode();
        fields.putObject("project").put("key", projectKey);
        fields.putObject("issuetype").put("name", issueType);
        fields.put("summary", summary);
        fields.set("description", adf(descriptionLines));
        labels.forEach(fields.withArray("labels")::add);
        ObjectNode body = JSON.createObjectNode();
        body.set("fields", fields);
        return send("POST", "/rest/api/3/issue", body).path("key").asText();
    }

    public void addComment(String issueKey, List<String> lines) throws IOException, InterruptedException {
        ObjectNode body = JSON.createObjectNode();
        body.set("body", adf(lines));
        send("POST", "/rest/api/3/issue/" + issueKey + "/comment", body);
    }

    /** Adds labels and removes others in one update (e.g. add automation-failed, remove automation-passed). */
    public void updateLabels(String issueKey, List<String> add, List<String> remove) throws IOException, InterruptedException {
        ObjectNode body = JSON.createObjectNode();
        var ops = body.putObject("update").putArray("labels");
        add.forEach(l -> ops.addObject().put("add", l));
        remove.forEach(l -> ops.addObject().put("remove", l));
        send("PUT", "/rest/api/3/issue/" + issueKey, body);
    }

    /** Links two issues, e.g. linkIssues("Relates", "KAN-8", "KAN-5"). */
    public void linkIssues(String linkType, String fromKey, String toKey) throws IOException, InterruptedException {
        ObjectNode body = JSON.createObjectNode();
        body.putObject("type").put("name", linkType);
        body.putObject("inwardIssue").put("key", toKey);
        body.putObject("outwardIssue").put("key", fromKey);
        send("POST", "/rest/api/3/issueLink", body);
    }

    // ------------------------------------------------------------------ HTTP

    private JsonNode get(String path) throws IOException, InterruptedException {
        return send("GET", path, null);
    }

    private JsonNode send(String method, String path, JsonNode body) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Authorization", authHeader)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(30));
        if (body == null) {
            request.GET();
        } else {
            request.header("Content-Type", "application/json")
                   .method(method, HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)));
        }
        HttpResponse<String> response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
        int code = response.statusCode();
        if (code < 200 || code >= 300) {
            String hint = switch (code) {
                case 401 -> " (bad email/token)";
                case 403 -> " (no permission)";
                case 404 -> " (no such issue, or you can't see it)";
                case 400 -> ": " + response.body().substring(0, Math.min(300, response.body().length()));
                default -> "";
            };
            throw new IOException("Jira " + method + " " + path + " -> HTTP " + code + hint);
        }
        return response.body().isBlank() ? JSON.createObjectNode() : JSON.readTree(response.body());
    }

    /** Plain text lines -> Atlassian Document Format (one paragraph per line). */
    static ObjectNode adf(List<String> lines) {
        ObjectNode doc = JSON.createObjectNode();
        doc.put("type", "doc");
        doc.put("version", 1);
        var content = doc.putArray("content");
        for (String line : lines) {
            var p = content.addObject();
            p.put("type", "paragraph");
            if (!line.isBlank()) {
                p.putArray("content").addObject().put("type", "text").put("text", line);
            }
        }
        return doc;
    }

    /** Flattens Jira's rich-text description (Atlassian Document Format) into plain text lines. */
    public static String adfToText(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return "";
        }
        if ("text".equals(node.path("type").asText())) {
            return node.path("text").asText();
        }
        StringBuilder sb = new StringBuilder();
        for (JsonNode child : node.path("content")) {
            sb.append(adfToText(child));
        }
        String type = node.path("type").asText();
        if (type.equals("paragraph") || type.equals("heading") || type.equals("tableRow")) {
            sb.append('\n');
        } else if (type.equals("tableCell") || type.equals("tableHeader")) {
            sb.append(" | ");
        }
        return sb.toString();
    }
}

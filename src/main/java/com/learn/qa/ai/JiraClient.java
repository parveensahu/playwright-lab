package com.learn.qa.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learn.qa.config.ConfigReader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

/**
 * Minimal read-only Jira Cloud REST client.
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

    private JsonNode get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Authorization", authHeader)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            String hint = switch (response.statusCode()) {
                case 401 -> " (bad email/token)";
                case 403 -> " (no permission)";
                case 404 -> " (no such issue, or you can't see it)";
                default -> "";
            };
            throw new IOException("Jira GET " + path + " -> HTTP " + response.statusCode() + hint);
        }
        return JSON.readTree(response.body());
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

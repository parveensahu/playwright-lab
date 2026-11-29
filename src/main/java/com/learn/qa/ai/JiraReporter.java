package com.learn.qa.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Step 15, pipeline step 7: reports a run back to Jira. Deterministic code, not an agent, because
 * this is the only irreversible, team-visible action in the pipeline.
 *
 * Inputs : ai/runs/<latest>/results.json      (what ran, for this story)
 *          ai/defects/<KEY>-defects.md        (drafted by defect-logger, APPROVED by a human)
 * Actions: 1. file every entry with "Status: APPROVED" and "Classification: PRODUCT_BUG" as a bug,
 *             link it to the story ("relates to"), and write "Jira: KAN-n" + "Status: FILED" back
 *          2. comment a run summary on the story
 *          3. label the story automation-passed / automation-failed
 *
 * Safety : DRY RUN by default: prints what it would do. Writes only with --apply.
 *          Never files DRAFT entries (human gate 2). Never files an entry twice (idempotent).
 *
 * Run: mvn -q compile exec:java -Dexec.mainClass=com.learn.qa.ai.JiraReporter -Dexec.args="KAN-5"           (dry run)
 *      mvn -q compile exec:java -Dexec.mainClass=com.learn.qa.ai.JiraReporter -Dexec.args="KAN-5 --apply"
 */
public class JiraReporter {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Pattern FIELD = Pattern.compile("^- ([A-Za-z /]+):\\s*(.*)$");

    /** One "## ..." section of the defects file. */
    record Defect(String heading, Map<String, String> fields, int startLine, int endLine) {
        String get(String name) {
            return fields.getOrDefault(name, "").trim();
        }
        boolean fileable() {
            return get("Status").toUpperCase().startsWith("APPROVED")
                    && get("Classification").toUpperCase().startsWith("PRODUCT_BUG")
                    && get("Jira").isBlank();
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            throw new IllegalArgumentException("usage: JiraReporter <STORY-KEY> [--apply]");
        }
        String story = args[0];
        boolean apply = List.of(args).contains("--apply");
        String project = story.substring(0, story.indexOf('-'));
        System.out.println(apply ? "MODE: APPLY (will write to Jira)" : "MODE: DRY RUN (nothing is written; add --apply)");

        JiraClient jira = new JiraClient();
        System.out.println("Jira user: " + jira.whoAmI());

        // ---- inputs
        Path resultsFile = latestRun();
        List<JsonNode> results = new ArrayList<>();
        JSON.readTree(resultsFile.toFile()).path("results").forEach(r -> {
            if (story.equals(r.path("story").asText())) {
                results.add(r);
            }
        });
        if (results.isEmpty()) {
            throw new IllegalStateException("No results for " + story + " in " + resultsFile + ". Run the tests first.");
        }
        Path defectsFile = Paths.get("ai/defects/" + story + "-defects.md");
        List<String> lines = Files.exists(defectsFile) ? new ArrayList<>(Files.readAllLines(defectsFile)) : new ArrayList<>();
        List<Defect> defects = parse(lines);

        // ---- 1. bugs (approved product bugs only)
        String bugType = jira.issueTypeNames(project).contains("Bug") ? "Bug" : "Task";
        List<String> filed = new ArrayList<>();
        for (Defect d : defects) {
            if (!d.fileable()) {
                System.out.printf("  skip  %-60s (Status=%s, Classification=%s%s)%n", d.heading(), d.get("Status"),
                        d.get("Classification"), d.get("Jira").isBlank() ? "" : ", already " + d.get("Jira"));
                continue;
            }
            String summary = "[" + story + "] " + d.heading();
            List<String> description = descriptionOf(d, story);
            List<String> labels = List.of("bug", "automation", "playwright-lab", "severity-" + d.get("Suggested severity").toLowerCase());
            System.out.printf("  FILE  %-60s as %s %s%n", d.heading(), bugType, labels);
            if (apply) {
                String key = jira.createIssue(project, bugType, summary, description, labels);
                jira.linkIssues("Relates", key, story);
                markFiled(lines, d, key);
                Files.write(defectsFile, lines);   // write back after EACH bug: a crash can't cause duplicates
                filed.add(key + " " + d.heading());
                System.out.println("        -> created " + key + ", linked to " + story);
            }
        }

        // ---- 2. comment + 3. label
        long failed = results.stream().filter(r -> "FAILED".equals(r.path("status").asText())).count();
        List<String> comment = comment(story, resultsFile, results, defects, filed);
        String label = failed == 0 ? "automation-passed" : "automation-failed";
        String other = failed == 0 ? "automation-failed" : "automation-passed";
        System.out.println("\nComment to post on " + story + ":\n  " + String.join("\n  ", comment));
        System.out.println("\nLabel: add " + label + ", remove " + other);
        if (apply) {
            jira.addComment(story, comment);
            jira.updateLabels(story, List.of(label), List.of(other));
            System.out.println("\nDone: comment posted and label set on " + story + ".");
        }
    }

    private static Path latestRun() throws IOException {
        try (Stream<Path> days = Files.list(Paths.get("ai/runs"))) {
            return days.filter(Files::isDirectory).map(d -> d.resolve("results.json")).filter(Files::exists)
                    .max(Path::compareTo)
                    .orElseThrow(() -> new IllegalStateException("No ai/runs/<date>/results.json. Run scripts/run-tests.sh."));
        }
    }

    static List<Defect> parse(List<String> lines) {
        List<Defect> out = new ArrayList<>();
        int start = -1;
        for (int i = 0; i <= lines.size(); i++) {
            boolean boundary = i == lines.size() || lines.get(i).startsWith("## ");
            if (boundary && start >= 0) {
                Map<String, String> fields = new LinkedHashMap<>();
                for (int j = start + 1; j < i; j++) {
                    Matcher m = FIELD.matcher(lines.get(j));
                    if (m.matches()) {
                        fields.put(m.group(1).trim(), m.group(2));
                    }
                }
                out.add(new Defect(lines.get(start).substring(3).trim(), fields, start, i));
            }
            if (boundary) {
                start = i;
            }
        }
        return out;
    }

    private static void markFiled(List<String> lines, Defect d, String key) {
        for (int j = d.startLine() + 1; j < d.endLine(); j++) {
            if (lines.get(j).startsWith("- Status:")) {
                lines.set(j, "- Status: FILED");
                lines.add(j + 1, "- Jira: " + key);
                return;
            }
        }
        lines.add(d.endLine(), "- Jira: " + key);
    }

    private static List<String> descriptionOf(Defect d, String story) {
        List<String> desc = new ArrayList<>();
        desc.add("Found by the playwright-lab QA pipeline while testing " + story + ".");
        desc.add("");
        d.fields().forEach((k, v) -> {
            if (!k.equals("Status") && !k.equals("Jira")) {
                desc.add(k + ": " + v);
            }
        });
        return desc;
    }

    private static List<String> comment(String story, Path run, List<JsonNode> results, List<Defect> defects, List<String> filed) {
        long passed = results.stream().filter(r -> "PASSED".equals(r.path("status").asText())).count();
        long failed = results.stream().filter(r -> "FAILED".equals(r.path("status").asText())).count();
        List<String> c = new ArrayList<>();
        c.add("Automated test run (playwright-lab pipeline), source " + run + ": " + passed + " passed, " + failed + " failed.");
        for (JsonNode r : results) {
            String row = r.path("dataRow").isNull() ? "" : " [" + r.path("dataRow").asText() + "]";
            c.add((r.path("status").asText().equals("PASSED") ? "PASS " : r.path("status").asText() + " ")
                    + r.path("testCase").asText() + " " + r.path("method").asText() + row);
        }
        if (!filed.isEmpty()) {
            c.add("Bugs filed after human approval: " + String.join("; ", filed));
        }
        long notProduct = defects.stream().filter(d -> !d.get("Classification").toUpperCase().startsWith("PRODUCT_BUG")).count();
        if (notProduct > 0) {
            c.add(notProduct + " failure group(s) were classified as test/flaky/environment issues and not filed as product bugs.");
        }
        return c;
    }
}

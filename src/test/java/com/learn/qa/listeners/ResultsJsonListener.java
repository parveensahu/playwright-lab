package com.learn.qa.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.learn.qa.annotations.TestCaseId;
import com.learn.qa.config.ConfigReader;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Writes target/results/results.json when the suite finishes: one entry per test result,
 * with its Jira story / test case ids, status, timing, error and evidence paths.
 *
 * THIS FILE IS A CONTRACT for the Part B agents. Field names are part of it:
 * only add fields; to rename or remove one, bump SCHEMA_VERSION and update every consumer.
 */
public class ResultsJsonListener implements ISuiteListener {

    public static final int SCHEMA_VERSION = 1;
    private static final Path OUTPUT = Paths.get("target/results/results.json");
    private static final int MAX_ERROR_LENGTH = 500;

    @Override
    public void onFinish(ISuite suite) {
        // TestNG has already collected every result (thread-safely, even in parallel runs),
        // so we read them once here instead of maintaining our own shared list.
        List<ITestResult> all = new ArrayList<>();
        for (ISuiteResult suiteResult : suite.getResults().values()) {
            ITestContext ctx = suiteResult.getTestContext();
            Stream.of(ctx.getPassedTests(), ctx.getFailedTests(), ctx.getSkippedTests())
                  .forEach(map -> all.addAll(map.getAllResults()));
        }
        // RetryAnalyzer: every attempt that was retried is stored by TestNG as SKIPPED with wasRetried().
        // Count them per test + data row, and report only the final attempt (with its attempt count).
        Map<String, Integer> retried = new HashMap<>();
        all.stream().filter(ITestResult::wasRetried).forEach(r -> retried.merge(key(r), 1, Integer::sum));
        List<Map<String, Object>> results = new ArrayList<>();
        all.stream().filter(r -> !r.wasRetried())
           .map(r -> toEntry(r, 1 + retried.getOrDefault(key(r), 0)))
           .forEach(results::add);
        results.sort(Comparator.comparing((Map<String, Object> e) -> (String) e.get("method"))
                               .thenComparing(e -> String.valueOf(e.get("dataRow"))));

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schemaVersion", SCHEMA_VERSION);
        root.put("generatedAt", Instant.now().toString());
        root.put("suite", suite.getName());
        root.put("browser", ConfigReader.get("browser"));
        root.put("baseUrl", ConfigReader.get("baseUrl"));
        root.put("summary", summary(results));
        root.put("results", results);

        write(root);
        System.out.println("[ResultsJsonListener] " + results.size() + " results -> " + OUTPUT.toAbsolutePath());
    }

    /** Identifies one test + data row across its retry attempts. */
    private static String key(ITestResult r) {
        return r.getMethod().getQualifiedName() + Arrays.deepToString(r.getParameters());
    }

    private static Map<String, Object> toEntry(ITestResult r, int attempts) {
        Method method = r.getMethod().getConstructorOrMethod().getMethod();
        TestCaseId ids = method.getAnnotation(TestCaseId.class);   // null if the test isn't traced yet
        Throwable error = r.getThrowable();

        Map<String, Object> e = new LinkedHashMap<>();             // LinkedHashMap keeps field order stable
        e.put("story", ids == null ? null : ids.story());
        e.put("testCase", ids == null ? null : ids.testCase());
        e.put("method", r.getTestClass().getRealClass().getSimpleName() + "." + r.getMethod().getMethodName());
        e.put("description", r.getMethod().getDescription());
        e.put("dataRow", r.getParameters().length > 0 ? String.valueOf(r.getParameters()[0]) : null);
        e.put("groups", List.of(r.getMethod().getGroups()));
        e.put("status", status(r.getStatus()));
        e.put("durationMs", r.getEndMillis() - r.getStartMillis());
        e.put("errorType", error == null ? null : error.getClass().getSimpleName());
        e.put("error", error == null ? null : shorten(error.getMessage()));
        e.put("screenshot", r.getAttribute(TestListener.SCREENSHOT_ATTR));   // set by TestListener on failure
        e.put("trace", r.getAttribute(TestListener.TRACE_ATTR));
        e.put("attempts", attempts);                               // 1 = no retry (RetryAnalyzer)
        e.put("flaky", attempts > 1 && r.getStatus() == ITestResult.SUCCESS);   // failed, then passed
        return e;
    }

    private static Map<String, Object> summary(List<Map<String, Object>> results) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("total", results.size());
        for (String st : List.of("PASSED", "FAILED", "SKIPPED")) {
            s.put(st.toLowerCase(), results.stream().filter(e -> st.equals(e.get("status"))).count());
        }
        s.put("flaky", results.stream().filter(e -> Boolean.TRUE.equals(e.get("flaky"))).count());
        s.put("untraced",results.stream().filter(e -> e.get("story") == null).count());
        return s;
    }

    private static String status(int testNgStatus) {
        return switch (testNgStatus) {
            case ITestResult.SUCCESS -> "PASSED";
            case ITestResult.FAILURE -> "FAILED";
            case ITestResult.SKIP -> "SKIPPED";
            default -> "UNKNOWN";
        };
    }

    /**
     * Keeps the human-meaningful part of an error for agents to read:
     * drops Playwright's internal JS stack ("stack=...") and the verbose "Call log:" section,
     * which are still available in full in the trace and the surefire report.
     */
    private static String shorten(String message) {
        if (message == null) {
            return null;
        }
        String text = message;
        for (String noise : List.of("\n  stack=", "\nCall log:")) {
            int cut = text.indexOf(noise);
            if (cut >= 0) {
                text = text.substring(0, cut);
            }
        }
        text = text.replace("Error {\n  message='", "").replace("\n  name='", " | ").strip();
        return text.length() > MAX_ERROR_LENGTH ? text.substring(0, MAX_ERROR_LENGTH) + "..." : text;
    }

    private static void write(Map<String, Object> root) {
        try {
            Files.createDirectories(OUTPUT.getParent());
            new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(OUTPUT.toFile(), root);
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot write " + OUTPUT, ex);
        }
    }
}

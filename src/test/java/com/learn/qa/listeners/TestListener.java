package com.learn.qa.listeners;

import com.learn.qa.core.PlaywrightFactory;
import io.qameta.allure.Allure;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Collects evidence for failed tests: full-page screenshot + Playwright trace,
 * saved under target/ and attached to the Allure report. Passing tests discard their trace.
 *
 * Why IInvokedMethodListener (not ITestListener.onTestFailure)?
 * afterInvocation runs on the test's own thread straight after the @Test method and BEFORE
 * @AfterMethod closes the browser, so the page and trace are guaranteed to still exist.
 */
public class TestListener implements IInvokedMethodListener {

    /** ITestResult attribute keys: other listeners (ResultsJsonListener) read the evidence paths from here. */
    public static final String SCREENSHOT_ATTR = "evidence.screenshot";
    public static final String TRACE_ATTR = "evidence.trace";

    private static final Path SCREENSHOTS = Paths.get("target/screenshots");
    private static final Path TRACES = Paths.get("target/traces");

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod()) {
            return;                                   // ignore @Before/@After configuration methods
        }
        if (result.getStatus() == ITestResult.FAILURE) {
            saveEvidence(result);
        } else {
            PlaywrightFactory.discardTrace();
        }
    }

    private void saveEvidence(ITestResult result) {
        String name = fileName(result);

        byte[] png = PlaywrightFactory.screenshot();
        if (png != null) {
            Path file = write(SCREENSHOTS.resolve(name + ".png"), png);
            Allure.addAttachment("Screenshot at failure", "image/png", new ByteArrayInputStream(png), ".png");
            result.setAttribute(SCREENSHOT_ATTR, file.toString());
            System.out.println("[TestListener] screenshot: " + file);
        }

        Path trace = PlaywrightFactory.saveTrace(TRACES.resolve(name + ".zip"));
        if (trace != null) {
            try {
                Allure.addAttachment("Playwright trace (open at trace.playwright.dev)", "application/zip",
                        Files.newInputStream(trace), ".zip");
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            result.setAttribute(TRACE_ATTR, trace.toString());
            System.out.println("[TestListener] trace: " + trace
                    + "  (view: mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI"
                    + " -D exec.args=\"show-trace " + trace + "\")");
        }
    }

    /** ClassName.method[-row] plus a timestamp, safe for any file system. DataProvider rows stay distinct. */
    private static String fileName(ITestResult result) {
        String base = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params.length > 0) {
            base += "-" + params[0];                  // first column, e.g. the 'case' label from users.json
        }
        return base.replaceAll("[^A-Za-z0-9._-]", "_") + "-" + System.currentTimeMillis();
    }

    private static Path write(Path file, byte[] bytes) {
        try {
            Files.createDirectories(file.getParent());
            return Files.write(file, bytes);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }
}

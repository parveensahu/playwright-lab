package com.learn.qa.core;

import com.learn.qa.config.ConfigReader;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;

import java.nio.file.Path;

/**
 * Creates and destroys Playwright objects, one set per thread, so tests can run in parallel
 * without sharing a browser. Each thread only ever sees its own objects via ThreadLocal.
 *
 * Usage: BaseTest calls initBrowser() in @BeforeMethod and tearDown() in @AfterMethod.
 * Evidence: TestListener calls screenshot() / saveTrace() on failure, discardTrace() otherwise.
 */
public final class PlaywrightFactory {

    private static final ThreadLocal<Playwright>     PW      = new ThreadLocal<>();
    private static final ThreadLocal<Browser>        BROWSER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Page>           PAGE    = new ThreadLocal<>();
    private static final ThreadLocal<Boolean>        TRACING = new ThreadLocal<>();

    private PlaywrightFactory() { }

    public static Page initBrowser(String browserName) {
        String name = browserName.trim().toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");

        Playwright pw = Playwright.create();
        PW.set(pw);
        pw.selectors().setTestIdAttribute("data-test");

        BrowserType browserType = switch (name) {
            case "chromium" -> pw.chromium();
            case "firefox"  -> pw.firefox();
            case "webkit"   -> pw.webkit();
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + browserName + ". Use chromium, firefox or webkit");
        };

        Browser browser = browserType.launch(new BrowserType.LaunchOptions().setHeadless(headless));
        BROWSER.set(browser);

        BrowserContext context = browser.newContext();
        CONTEXT.set(context);

        // Record always, keep only on failure (the listener calls saveTrace() or discardTrace()).
        if (ConfigReader.getBoolean("traceOnFailure")) {
            context.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true)
                    .setSnapshots(true)
                    .setSources(true));
            TRACING.set(true);
        }

        Page page = context.newPage();
        page.setDefaultTimeout(ConfigReader.getInt("defaultTimeoutMs"));
        PAGE.set(page);

        System.out.println("[" + Thread.currentThread().getName() + "] Running on: "
                + browser.browserType().name());
        return page;
    }

    public static Page getPage() {
        Page page = PAGE.get();
        if (page == null) {
            throw new IllegalStateException(
                    "No page for thread " + Thread.currentThread().getName() + ". Was initBrowser() called?");
        }
        return page;
    }

    // ------------------------------------------------------------------ evidence (Step 8)

    /** Screenshot of this thread's page, or null if there is no page (e.g. setup failed early). */
    public static byte[] screenshot() {
        Page page = PAGE.get();
        if (page == null || page.isClosed()) {
            return null;
        }
        return page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
    }

    /** Stops tracing and writes the trace zip. Returns the path, or null if no trace was running. */
    public static Path saveTrace(Path zip) {
        BrowserContext context = CONTEXT.get();
        if (context == null || !Boolean.TRUE.equals(TRACING.get())) {
            return null;
        }
        context.tracing().stop(new Tracing.StopOptions().setPath(zip));
        TRACING.set(false);
        return zip;
    }

    /** Stops tracing without writing anything (passing tests keep the disk clean). */
    public static void discardTrace() {
        BrowserContext context = CONTEXT.get();
        if (context != null && Boolean.TRUE.equals(TRACING.get())) {
            context.tracing().stop();
            TRACING.set(false);
        }
    }

    /** Null-safe: works even if initBrowser() failed halfway. Always clears the ThreadLocals. */
    public static void tearDown() {
        try {
            if (CONTEXT.get() != null) {
                CONTEXT.get().close();
            }
        } finally {
            try {
                if (BROWSER.get() != null) {
                    BROWSER.get().close();
                }
            } finally {
                try {
                    if (PW.get() != null) {
                        PW.get().close();
                    }
                } finally {
                    TRACING.remove();
                    PAGE.remove();
                    CONTEXT.remove();
                    BROWSER.remove();
                    PW.remove();
                }
            }
        }
    }
}

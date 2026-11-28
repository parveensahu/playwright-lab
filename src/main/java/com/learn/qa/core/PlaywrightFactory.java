package com.learn.qa.core;

import com.learn.qa.config.ConfigReader;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

/**
 * Creates and destroys Playwright objects, one set per thread, so tests can run in parallel
 * without sharing a browser. Each thread only ever sees its own objects via ThreadLocal.
 *
 * Usage: BaseTest calls initBrowser() in @BeforeMethod and tearDown() in @AfterMethod.
 */
public final class PlaywrightFactory {

    private static final ThreadLocal<Playwright>     PW      = new ThreadLocal<>();
    private static final ThreadLocal<Browser>        BROWSER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Page>           PAGE    = new ThreadLocal<>();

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
                    PAGE.remove();
                    CONTEXT.remove();
                    BROWSER.remove();
                    PW.remove();
                }
            }
        }
    }
}

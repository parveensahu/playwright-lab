package com.learn.qa.labs.advanced;

import com.learn.qa.config.ConfigReader;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.LoginPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 7, Lab 9: Playwright's debugging tools.
 *
 *   Codegen (record actions, suggests locators):
 *     mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="codegen https://www.saucedemo.com"
 *
 *   Inspector (step through a test line by line):
 *     PWDEBUG=1 mvn test -DsuiteXml=labs.xml -Dtest=InspectorLab#recordTrace        (any test, no code change)
 *     mvn test -DsuiteXml=labs.xml -Dpause=true -Dheadless=false                    (page.pause() below)
 *
 *   Trace viewer (replay a recorded run: DOM snapshots, network, console, per action):
 *     mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="show-trace target/traces/lab9-checkout.zip"
 *     or drag the zip onto https://trace.playwright.dev (runs locally in your browser)
 */
public class InspectorLab {

    private static final Path TRACE = Paths.get("target/traces/lab9-checkout.zip");

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    @BeforeMethod
    public void start() {
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(ConfigReader.getBoolean("headless")));
        context = browser.newContext();
        page = context.newPage();
    }

    @Test(description = "Record a trace of a short flow, to open in the trace viewer (preview of Step 8)")
    public void recordTrace() {
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)    // filmstrip of the page
                .setSnapshots(true)      // full DOM before/after every action: you can inspect elements later
                .setSources(true));      // the Java source line for each step

        page.navigate(ConfigReader.get("baseUrl"));
        InventoryPage inventory = new LoginPage(page).login("standard_user", "secret_sauce");
        inventory.addToCart("Sauce Labs Backpack");
        assertThat(inventory.cartBadge()).hasText("1");
        inventory.openCart();

        context.tracing().stop(new Tracing.StopOptions().setPath(TRACE));
        Assert.assertTrue(Files.exists(TRACE), "trace file should exist at " + TRACE);
        System.out.println("[InspectorLab] trace saved: " + TRACE.toAbsolutePath());
    }

    @Test(description = "page.pause(): stops here and opens the Inspector. Only with -Dpause=true")
    public void pauseForInspector() {
        if (!Boolean.getBoolean("pause")) {
            throw new SkipException("Run with -Dpause=true -Dheadless=false to open the Inspector");
        }
        page.navigate(ConfigReader.get("baseUrl"));
        page.pause();   // Inspector opens: try 'Pick locator', step over, then Resume
        new LoginPage(page).login("standard_user", "secret_sauce");
    }

    @AfterMethod(alwaysRun = true)
    public void stop() {
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}

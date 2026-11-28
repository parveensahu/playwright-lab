package com.learn.qa.labs.advanced;

import com.learn.qa.config.ConfigReader;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.LoginPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 7, Lab 1: log in once, save the session (cookies + localStorage) to a file,
 * then start new contexts already logged in.
 *
 * The state file IS a logged-in session: keep it under target/ (git-ignored), never commit it.
 * Run: mvn clean test -DsuiteXml=labs.xml
 */
public class StorageStateLab {

    private static final Path STATE = Paths.get("target/auth/standard_user.json");

    private Playwright playwright;
    private Browser browser;
    private long uiLoginMs;

    @BeforeClass
    public void loginOnceAndSaveState() {
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(ConfigReader.getBoolean("headless")));

        long start = System.nanoTime();
        BrowserContext context = browser.newContext();
        Page page = context.newPage();
        page.navigate(ConfigReader.get("baseUrl"));
        new LoginPage(page).login("standard_user", "secret_sauce");

        // Wait for PROOF of login before saving, otherwise we'd save a logged-out state.
        assertThat(page).hasURL(Pattern.compile(".*/inventory\\.html"));

        context.storageState(new BrowserContext.StorageStateOptions().setPath(STATE));
        uiLoginMs = (System.nanoTime() - start) / 1_000_000;
        context.close();

        System.out.println("[StorageStateLab] UI login + save state: " + uiLoginMs + " ms -> " + STATE.toAbsolutePath());
    }

    @Test(description = "A context created from the saved state is already logged in")
    public void reuseSavedLogin() {
        long start = System.nanoTime();
        BrowserContext context = browser.newContext(new Browser.NewContextOptions().setStorageStatePath(STATE));
        try {
            Page page = context.newPage();
            page.navigate(ConfigReader.get("baseUrl") + "/inventory.html");   // straight past the login page

            assertThat(new InventoryPage(page).items()).hasCount(6);

            long reuseMs = (System.nanoTime() - start) / 1_000_000;
            System.out.println("[StorageStateLab] Reused state: " + reuseMs + " ms (UI login was " + uiLoginMs + " ms)");
        } finally {
            context.close();
        }
    }

    @Test(description = "Control: without the saved state, SauceDemo sends you back to the login page")
    public void withoutStateIsRedirectedToLogin() {
        BrowserContext context = browser.newContext();
        try {
            Page page = context.newPage();
            page.navigate(ConfigReader.get("baseUrl") + "/inventory.html");

            assertThat(new LoginPage(page).errorMessage())
                    .containsText("You can only access '/inventory.html' when you are logged in");
        } finally {
            context.close();
        }
    }

    @AfterClass(alwaysRun = true)
    public void cleanup() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}

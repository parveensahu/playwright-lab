package com.learn.qa.labs.advanced;

import com.learn.qa.config.ConfigReader;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicReference;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 7, Lab 5: three things that live "outside" the normal page.
 *   frames  -> page.frameLocator(...)            (a separate document inside the page)
 *   dialogs -> page.onDialog(d -> d.accept())    (native JS alert/confirm/prompt)
 *   tabs    -> context.waitForPage(() -> click)  (a new Page in the same context)
 *
 * Uses the-internet.herokuapp.com. Its pages have no test ids or labels on these elements,
 * so a few CSS selectors (frame names, #result) are the best available option here.
 */
public class FramesDialogsTabsLab {

    private static final String SITE = "https://the-internet.herokuapp.com";

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    @BeforeClass
    public void startBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(ConfigReader.getBoolean("headless")));
    }

    @BeforeMethod
    public void newContext() {
        context = browser.newContext();
        page = context.newPage();
    }

    // ---------------------------------------------------------------- frames

    @Test(description = "Nested frames: chain frameLocator() through each level, then locate inside")
    public void readTextInsideNestedFrame() {
        page.navigate(SITE + "/nested_frames");

        // page.getByText("MIDDLE") would NOT find it: frame content is a separate document.
        assertThat(page.getByText("MIDDLE")).hasCount(0);

        FrameLocator middle = page.frameLocator("frame[name='frame-top']")
                                  .frameLocator("frame[name='frame-middle']");
        assertThat(middle.getByText("MIDDLE")).isVisible();

        FrameLocator bottom = page.frameLocator("frame[name='frame-bottom']");
        assertThat(bottom.getByText("BOTTOM")).isVisible();
    }

    // --------------------------------------------------------------- dialogs

    @Test(description = "Alert: accept it; the page reports success")
    public void acceptAlert() {
        page.navigate(SITE + "/javascript_alerts");
        AtomicReference<String> dialogText = new AtomicReference<>();

        page.onceDialog(dialog -> {                // handler must be registered BEFORE the click
            dialogText.set(dialog.message());
            dialog.accept();
        });
        clickButton("Click for JS Alert");

        Assert.assertEquals(dialogText.get(), "I am a JS Alert");
        assertThat(result()).hasText("You successfully clicked an alert");
    }

    @Test(description = "Confirm: dismiss it (Cancel); the page sees the choice")
    public void dismissConfirm() {
        page.navigate(SITE + "/javascript_alerts");

        page.onceDialog(dialog -> dialog.dismiss());
        clickButton("Click for JS Confirm");

        assertThat(result()).hasText("You clicked: Cancel");
    }

    @Test(description = "Prompt: type an answer and accept")
    public void answerPrompt() {
        page.navigate(SITE + "/javascript_alerts");

        page.onceDialog(dialog -> dialog.accept("Playwright"));
        clickButton("Click for JS Prompt");

        assertThat(result()).hasText("You entered: Playwright");
    }

    // ------------------------------------------------------------------ tabs

    @Test(description = "New tab: wait for it while clicking, then work with the new Page object")
    public void switchToNewTab() {
        page.navigate(SITE + "/windows");

        Page newTab = context.waitForPage(() ->
                page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Click Here")).click());

        newTab.waitForLoadState();
        assertThat(newTab.getByRole(AriaRole.HEADING)).hasText("New Window");
        Assert.assertEquals(context.pages().size(), 2, "the context should now have two tabs");

        newTab.close();
        assertThat(page.getByRole(AriaRole.HEADING)).hasText("Opening a new window");   // original still usable
    }

    // --------------------------------------------------------------- helpers

    private void clickButton(String name) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name)).click();
    }

    private Locator result() {
        return page.locator("#result");   // plain <p id="result">: no role, label or test id
    }

    @AfterMethod(alwaysRun = true)
    public void closeContext() {
        if (context != null) {
            context.close();
        }
    }

    @AfterClass(alwaysRun = true)
    public void stopBrowser() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}

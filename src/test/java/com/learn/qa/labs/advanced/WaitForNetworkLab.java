package com.learn.qa.labs.advanced;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learn.qa.config.ConfigReader;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 7, Lab 3: wait for a specific network call, not just a UI element.
 *
 * Pattern: page.waitForResponse(matcher, () -> action)
 *   - the listener is registered BEFORE the action runs, so a fast response can't be missed
 *   - returns the Response, so the test can also check status and body
 *
 * Uses Playwright's demo app, which loads its list from GET /api/v1/fruits.
 */
public class WaitForNetworkLab {

    private static final String FRUITS_APP = "https://demo.playwright.dev/api-mocking";
    private static final String FRUITS_API = "**/api/v1/fruits";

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

    @Test(description = "waitForResponse by URL glob: check the API answer AND that the UI shows all of it")
    public void uiShowsEveryItemTheApiReturned() throws Exception {
        Response response = page.waitForResponse(FRUITS_API, () -> page.navigate(FRUITS_APP));

        Assert.assertEquals(response.status(), 200);
        JsonNode fruits = new ObjectMapper().readTree(response.text());
        int apiCount = fruits.size();
        System.out.println("[WaitForNetworkLab] API returned " + apiCount + " fruits");

        // The UI must render exactly what the API sent: a cheap UI <-> API consistency check.
        assertThat(page.getByRole(AriaRole.LISTITEM)).hasCount(apiCount);
        assertThat(page.getByText(fruits.get(0).get("name").asText())).isVisible();
    }

    @Test(description = "waitForResponse with a predicate: match on method, URL and status together")
    public void waitWithPredicate() throws Exception {
        Response response = page.waitForResponse(
                r -> r.url().contains("/api/v1/fruits")
                        && r.request().method().equals("GET")
                        && r.ok(),
                () -> page.navigate(FRUITS_APP));

        // Note: this demo "API" is a static file on GitHub Pages, served as application/octet-stream,
        // so we check the body really is a JSON array instead of trusting the content-type header.
        JsonNode body = new ObjectMapper().readTree(response.text());
        Assert.assertTrue(body.isArray() && body.size() > 0, "fruits API should return a non-empty JSON array");
    }

    @Test(description = "waitForRequest: inspect what the page SENT (method, URL, headers)")
    public void inspectOutgoingRequest() {
        Request request = page.waitForRequest(FRUITS_API, () -> page.navigate(FRUITS_APP));

        Assert.assertEquals(request.method(), "GET");
        Assert.assertTrue(request.url().startsWith("https://demo.playwright.dev/"),
                "request should go to the app's own origin, was: " + request.url());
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

package com.learn.qa.labs.advanced;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.learn.qa.config.ConfigReader;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.LoginPage;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 7, Lab 2: page.route() intercepts requests before they leave the browser.
 *   abort()   -> block it            (speed, no third-party noise)
 *   fulfill() -> answer it yourself  (no backend needed, force edge cases)
 *   fetch()   -> call the real server, then change the answer
 *
 * SauceDemo has no API, so the mocking tests use Playwright's own demo app,
 * which loads its list from GET /api/v1/fruits.
 */
public class NetworkInterceptionLab {

    private static final String FRUITS_APP = "https://demo.playwright.dev/api-mocking";
    private static final String FRUITS_API = "*/**/api/v1/fruits";

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    @BeforeClass
    public void startBrowser() {
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(ConfigReader.getBoolean("headless")));
    }

    @BeforeMethod
    public void newContext() {
        context = browser.newContext();   // fresh context per test: routes never leak between tests
        page = context.newPage();
    }

    @Test(description = "abort(): block every image; the shop still works without them")
    public void blockImages() {
        AtomicInteger blocked = new AtomicInteger();
        page.onRequestFailed(request -> blocked.incrementAndGet());

        page.route("**/*.{png,jpg,jpeg,svg}", Route::abort);

        page.navigate(ConfigReader.get("baseUrl"));
        InventoryPage inventory = new LoginPage(page).login("standard_user", "secret_sauce");

        assertThat(inventory.items()).hasCount(6);   // functionality unaffected

        // naturalWidth is 0 for an image that never loaded
        Object firstImageWidth = inventory.items().first().getByRole(AriaRole.IMG)
                .evaluate("img => img.naturalWidth");
        Assert.assertEquals(((Number) firstImageWidth).intValue(), 0, "image should not have loaded");
        Assert.assertTrue(blocked.get() > 0, "expected some image requests to be blocked");
        System.out.println("[NetworkLab] blocked image requests: " + blocked.get());
    }

    @Test(description = "fulfill(): replace the API response entirely, no backend involved")
    public void mockApiResponse() {
        page.route(FRUITS_API, route -> route.fulfill(new Route.FulfillOptions()
                .setStatus(200)
                .setContentType("application/json")
                .setBody("[{\"name\": \"Strawberry\", \"id\": 21}]")));

        page.navigate(FRUITS_APP);

        assertThat(page.getByText("Strawberry")).isVisible();
        assertThat(page.getByRole(AriaRole.LISTITEM)).hasCount(1);   // ONLY our fake data, nothing real
    }

    @Test(description = "fetch() + fulfill(): call the real API, then add an item to its answer")
    public void modifyRealResponse() throws Exception {
        page.route(FRUITS_API, route -> {
            APIResponse real = route.fetch();                          // the real server's answer
            try {
                ArrayNode fruits = (ArrayNode) new ObjectMapper().readTree(real.text());
                fruits.addObject().put("name", "Loquat").put("id", 100);
                route.fulfill(new Route.FulfillOptions()
                        .setResponse(real)                             // keep real status + headers
                        .setBody(fruits.toString()));
            } catch (Exception e) {
                route.abort();
            }
        });

        page.navigate(FRUITS_APP);

        assertThat(page.getByText("Loquat")).isVisible();             // our injected item
        assertThat(page.getByText("Strawberry")).isVisible();         // a real item is still there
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

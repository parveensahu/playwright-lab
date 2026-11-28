package com.learn.qa;
import com.learn.qa.config.ConfigReader;

import org.testng.annotations.*;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginTest {

    Playwright playwright;
    Browser browser;
    BrowserContext browserContext;
    Page page;
    
    @BeforeMethod(alwaysRun = true)
    public void setUp(){
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        boolean headless = ConfigReader.getBoolean("headless");
        String browserName = ConfigReader.get("browser").toLowerCase();
        BrowserType browserType = switch (browserName) {
            case "chromium" -> playwright.chromium();
            case "firefox"  -> playwright.firefox();
            case "webkit"   -> playwright.webkit();
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + browserName + ". Use chromium, firefox or webkit");
        };
        browser = browserType.launch(new BrowserType.LaunchOptions().setHeadless(headless));
        browserContext = browser.newContext();
        page = browserContext.newPage();
        ConfigReader.getInt("defaultTimeoutMs");
        page.setDefaultTimeout(ConfigReader.getInt("defaultTimeoutMs"));
        page.navigate(ConfigReader.get("baseUrl"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(){
        browserContext.close();
        browser.close();
        playwright.close();
    }

    @Test(groups = {"smoke"}, description = "Valid user lands on the product list")
    public void validLoginShowsProducts(){
        page.getByPlaceholder("Username").fill("standard_user");
        page.getByPlaceholder("Password").fill("secret_sauce");
        page.getByTestId("login-button").click();

        assertThat(page).hasURL("https://www.saucedemo.com/inventory.html");
        assertThat(page.getByTestId("inventory-item")).hasCount(6);
    } 

    @Test(groups = {"regression"}, description = "Error show to locked out user")
    public void lockedOutUserSeesError(){
        page.getByPlaceholder("Username").fill("locked_out_user");
        page.getByPlaceholder("Password").fill("secret_sauce");
        page.getByTestId("login-button").click();
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("Epic sadface: Sorry, this user has been locked out.");
    } 
    
}

package com.learn.qa;

import org.testng.annotations.*;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class LoginTest {

    Playwright playwright;
    Browser browser;
    BrowserContext browserContext;
    Page page;
    
    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(@Optional("chromium") String browserName){
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        //headless unless you run: mvn test -Dheadless=false
        boolean headless = Boolean.parseBoolean(System.getProperty("headless","true"));
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));
        browserContext = browser.newContext();
        System.out.println("Running on: "+browserName);
        page = browserContext.newPage();
        page.navigate("https://www.saucedemo.com");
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

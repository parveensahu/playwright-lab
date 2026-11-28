package com.learn.qa.labs;

import java.nio.file.Paths;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;

public class FirstScript{
    public static void main(String[] args) {
        // 1. Start the playwright driver.
        try(Playwright playwright = Playwright.create()){
        // Sauce Demo uses data-test, not the default data-testid
        playwright.selectors().setTestIdAttribute("data-test");

    
        // 2. Launch the chromium browser, headless = false
        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false).setSlowMo(800));

        // 3. Create an isolated session and open tab in it
        BrowserContext browserContext = browser.newContext();
        Page page = browserContext.newPage();

        // 4. Go to a website and read facts from the page
        page.navigate("https://www.saucedemo.com");
        System.out.println("Title:" + page.title());
        System.out.println("URL:" + page.url());

        // By placeholder, then by role + accessible name
        page.getByPlaceholder("Username").fill("standard_user");
        page.getByPlaceholder("Password").fill("secret_sauce");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();

        // A locator that matches MANY elements
            Locator names = page.getByTestId("inventory-item-name");
            names.first().waitFor(); // count() doesn't auto-wait, so wait for the list to render
            System.out.println("Product count: " + names.count());
            System.out.println("All names:     " + names.allInnerTexts());
            System.out.println("First:         " + names.first().innerText());
            System.out.println("Last:          " + names.last().innerText());
            System.out.println("Third:         " + names.nth(2).innerText());

        // Same thing with CSS, to compare
            System.out.println("CSS count:     " + page.locator(".inventory_item").count());

        // Narrow down: find the product card containing "Backpack", then click inside it
            Locator backpackCard = page.getByTestId("inventory-item")
                    .filter(new Locator.FilterOptions().setHasText("Backpack"));
            backpackCard.getByRole(AriaRole.BUTTON,
                    new Locator.GetByRoleOptions().setName("Add to cart")).click();

            System.out.println("Cart badge:    " + page.getByTestId("shopping-cart-badge").innerText());

        // 5. Save evidence
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("first.png")));

        // 6. Close the browser
        page.close();
        }
    }
}
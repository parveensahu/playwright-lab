package com.learn.qa.labs;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class AssertionsLab {
    public static void main(String[] args) {
        try(Playwright playwright = Playwright.create()) {
            playwright.selectors().setTestIdAttribute("data-test");
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false).setSlowMo(400));

            Page page = browser.newContext().newPage();

            //---------- Part1: Assertion on real login-----------
            page.navigate("https://www.saucedemo.com");
            page.getByPlaceholder("Username").fill("standard_user");
            page.getByPlaceholder("Password").fill("secret_sauce");
            page.getByTestId("login-button").click();

            assertThat(page).hasURL("https://www.saucedemo.com/inventory.html");
            assertThat(page).hasTitle("Swag Labs");
            assertThat(page.getByTestId("inventory-item")).hasCount(6);
            assertThat(page.getByTestId("shopping-cart-badge")).hasCount(0);
            assertThat(page.getByTestId("error")).not().isVisible();
            System.out.println("Part 1: all assertions passed");

            //------------ Part 2: retry vs snapshot ----------
            // The text appears only after 2 seconds
            page.setContent("""
                <p id='msg'></p>
                <script>setTimeout(() => document.getElementById('msg').textContent = 'Done', 2000);</script>
                """);
            System.out.println("Snapshot read right now: '" + page.locator("#msg").innerText() + "'");
            assertThat(page.locator("#msg")).hasText("Done");   // waits up to 5 s, then passes
            System.out.println("Part 2: web-first assertion waited and passed");

            // ---------- Part 3: what a failed assertion looks like ----------
            try {
                assertThat(page.locator("#msg")).hasText("Wrong text",
                        new LocatorAssertions.HasTextOptions().setTimeout(2000));
            } catch (RuntimeException | AssertionError e) {
                System.out.println("Part 3: failed as expected with " + e.getClass().getSimpleName());
                System.out.println(e.getMessage().lines().limit(4).toList());
            }


            }

           
        }
    }


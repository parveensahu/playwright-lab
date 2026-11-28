package com.learn.qa.labs;

import com.learn.qa.base.BaseTest;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.Test;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 4 checkpoint: four independent tests that must pass when run at the same time.
 * Each uses a different user, so a cross-thread mix-up would show up as a wrong result.
 * Run with: mvn clean test -DsuiteXml=parallel.xml
 */
public class ParallelTest extends BaseTest {

    private static final Pattern INVENTORY_URL = Pattern.compile(".*inventory\\.html");

    @Test
    public void standardUser() {
        login("standard_user");
        assertThat(page()).hasURL(INVENTORY_URL);
    }

    @Test
    public void problemUser() {
        login("problem_user");
        assertThat(page()).hasURL(INVENTORY_URL);
    }

    @Test
    public void performanceGlitchUser() {
        login("performance_glitch_user");   // deliberately slow (~5s) on SauceDemo
        assertThat(page()).hasURL(INVENTORY_URL);
    }

    @Test
    public void lockedOutUser() {
        login("locked_out_user");
        assertThat(page().getByRole(AriaRole.ALERT)).containsText("locked out");
    }

    // Temporary helper. In Step 5 this becomes LoginPage.login(user, pass).
    private void login(String user) {
        System.out.println("[" + Thread.currentThread().getName() + "] login as " + user);
        page().getByPlaceholder("Username").fill(user);
        page().getByPlaceholder("Password").fill("secret_sauce");
        page().getByTestId("login-button").click();
    }
}

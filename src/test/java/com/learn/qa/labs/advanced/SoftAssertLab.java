package com.learn.qa.labs.advanced;

import com.learn.qa.base.BaseTest;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 7, Lab 7: hard vs soft assertions.
 *
 *   Hard (Assert / Playwright assertThat): stops the test at the first failure.
 *   Soft (TestNG SoftAssert):             records failures, keeps going, reports ALL at assertAll().
 *
 * Rules:
 *   1. new SoftAssert() inside each test, never a shared field (failures would leak between tests/threads)
 *   2. always end with assertAll(), or failures are silently swallowed and the test passes
 *   3. SoftAssert does not retry: use it for data you've already read, not for live UI state
 */
public class SoftAssertLab extends BaseTest {

    @Test(description = "SoftAssert keeps going and reports every failure together at assertAll()")
    public void softAssertCollectsAllFailures() {
        SoftAssert soft = new SoftAssert();
        soft.assertEquals(1, 2, "first check");
        soft.assertEquals("cart", "basket", "second check");
        soft.assertTrue(true, "third check");          // passes: not reported

        // Both failures surface in ONE error. A hard Assert would have stopped at "first check".
        try {
            soft.assertAll();
            Assert.fail("assertAll() should have thrown");
        } catch (AssertionError e) {
            System.out.println("[SoftAssertLab] assertAll() reported:\n" + e.getMessage());
            Assert.assertTrue(e.getMessage().contains("first check"), "missing first failure");
            Assert.assertTrue(e.getMessage().contains("second check"), "missing second failure");
            Assert.assertFalse(e.getMessage().contains("third check"), "passing check should not be reported");
        }
    }

    @Test(description = "Good use: several independent checks on data already read from the page")
    public void productCatalogueChecks() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");
        List<String> names = inventory.productNames();   // read once (waits for the list), then plain data
        List<Double> prices = inventory.prices();

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(names.size(), 6, "product count");
        soft.assertEquals(prices.size(), names.size(), "every product has a price");
        soft.assertTrue(prices.stream().allMatch(p -> p > 0), "all prices positive: " + prices);
        soft.assertEquals(names.get(0), "Sauce Labs Backpack", "default sort is A-Z");
        soft.assertEquals(prices.get(0), 29.99, "backpack price");
        soft.assertAll();   // ← never forget this line
    }

    @Test(description = "UI state: keep Playwright's retrying assertThat, and make it soft yourself")
    public void softButStillRetrying() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        SoftAssert soft = new SoftAssert();
        softly(soft, "6 products shown", () -> assertThat(inventory.items()).hasCount(6));
        softly(soft, "cart starts empty", () -> assertThat(inventory.cartBadge()).isHidden());
        softly(soft, "tab title", () -> assertThat(page()).hasTitle("Swag Labs"));
        soft.assertAll();
    }

    /**
     * Runs a Playwright assertion (which retries until its timeout) and, if it still fails,
     * records the failure in the SoftAssert instead of stopping the test.
     */
    private static void softly(SoftAssert soft, String what, Runnable playwrightAssertion) {
        try {
            playwrightAssertion.run();
        } catch (AssertionError e) {
            soft.fail(what + ": " + e.getMessage());
        }
    }
}

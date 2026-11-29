package com.learn.qa;

import com.learn.qa.base.BaseTest;
import com.learn.qa.config.ConfigReader;
import com.learn.qa.data.SortData;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.InventoryPage.Product;
import com.learn.qa.pages.LoginPage;
import com.learn.qa.annotations.TestCaseId;
import com.microsoft.playwright.assertions.PageAssertions;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.learn.qa.data.SortData.HIGH_TO_LOW;
import static com.learn.qa.data.SortData.LOW_TO_HIGH;
import static com.learn.qa.data.SortData.PRICE_HIGH_TO_LOW;
import static com.learn.qa.data.SortData.PRICE_LOW_TO_HIGH;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Feature("Inventory")
public class InventoryTest extends BaseTest {

    @TestCaseId(story = "KAN-5", testCase = "TC-KAN-5-01")
    @Issue("KAN-5")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"smoke"}, description = "Sorting by price low to high orders products by ascending price")
    public void sortByPriceLowToHigh() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        List<Product> actual = inventory.sortBy(LOW_TO_HIGH).products();

        Assert.assertEquals(actual.size(), 6, "Number of products after '" + LOW_TO_HIGH + "'");
        Assert.assertEquals(actual, expectedAllowingTie(actual, PRICE_LOW_TO_HIGH),
                "Name + price order after '" + LOW_TO_HIGH + "'");
    }

    @TestCaseId(story = "KAN-5", testCase = "TC-KAN-5-02")
    @Issue("KAN-5")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"}, description = "Sorting by price high to low orders products by descending price")
    public void sortByPriceHighToLow() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        List<Product> actual = inventory.sortBy(HIGH_TO_LOW).products();

        Assert.assertEquals(actual.size(), 6, "Number of products after '" + HIGH_TO_LOW + "'");
        Assert.assertEquals(actual, expectedAllowingTie(actual, PRICE_HIGH_TO_LOW),
                "Name + price order after '" + HIGH_TO_LOW + "'");
    }

    @TestCaseId(story = "KAN-5", testCase = "TC-KAN-5-04")
    @Issue("KAN-5")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"},
          description = "Changing the price sort re-orders the list and the dropdown shows the active option")
    public void changingPriceSortReordersListAndLabel() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");
        String inventoryUrl = ConfigReader.get("baseUrl") + "/inventory.html";

        String[] steps = {LOW_TO_HIGH, HIGH_TO_LOW, LOW_TO_HIGH};
        for (int i = 0; i < steps.length; i++) {
            String option = steps[i];
            String step = "Step " + (i + 1) + " ('" + option + "')";
            List<Product> expected = option.equals(LOW_TO_HIGH) ? PRICE_LOW_TO_HIGH : PRICE_HIGH_TO_LOW;

            inventory.sortBy(option);

            // Retrying check first: it also waits until the page has applied the new sort.
            assertThat(inventory.activeSortLabel()).hasText(option);
            assertThat(page()).hasURL(inventoryUrl);
            List<Product> actual = inventory.products();
            Assert.assertEquals(actual.size(), 6, step + ": number of products");
            Assert.assertEquals(actual, expectedAllowingTie(actual, expected), step + ": name + price order");
        }
    }

    /**
     * TC-KAN-5-05. One run per account and direction (see SortData), so e.g. a broken
     * "high to low" for problem_user is reported even if its "low to high" also fails.
     * Gate 1: failures for these accounts are product bugs and must stay failing.
     */
    @TestCaseId(story = "KAN-5", testCase = "TC-KAN-5-05")
    @Issue("KAN-5")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"},
          dataProvider = "otherShopperPriceSorts", dataProviderClass = SortData.class,
          description = "Price sort gives the correct order for every other shopper account")
    public void priceSortIsCorrectForOtherShoppers(String testCase, String user, String option, int loginWaitMs) {
        // Playwright silently dismisses native dialogs unless we listen, so record every one
        // (error_user shows an alert() when sorting). Dismissing keeps the page usable.
        List<String> dialogs = new CopyOnWriteArrayList<>();
        page().onDialog(dialog -> {
            dialogs.add(dialog.type() + ": " + dialog.message());
            dialog.dismiss();
        });

        InventoryPage inventory = new LoginPage(page()).login(user, "secret_sauce");
        // Precondition: landed on the products page. Longer wait only for the deliberately slow account.
        assertThat(page()).hasURL(ConfigReader.get("baseUrl") + "/inventory.html",
                new PageAssertions.HasURLOptions().setTimeout(loginWaitMs));

        // The case runs step 2 (low to high) before step 3 (high to low): follow that order,
        // but judge this row only on what happens after its own selection.
        if (option.equals(HIGH_TO_LOW)) {
            inventory.sortBy(LOW_TO_HIGH);
        }
        dialogs.clear();
        inventory.sortBy(option);

        // Soft assertions: label, order and dialogs are all reported even if one of them fails.
        SoftAssert soft = new SoftAssert();
        recordFailure(soft, () -> assertThat(inventory.activeSortLabel()).hasText(option));
        List<Product> actual = inventory.products();
        List<Product> expected = option.equals(LOW_TO_HIGH) ? PRICE_LOW_TO_HIGH : PRICE_HIGH_TO_LOW;
        soft.assertEquals(actual.size(), 6, user + ": number of products after '" + option + "'");
        soft.assertEquals(actual, expectedAllowingTie(actual, expected),
                user + ": name + price order after '" + option + "'");
        List<String> seen = List.copyOf(dialogs);
        soft.assertTrue(seen.isEmpty(), user + ": dialog shown after '" + option + "': " + seen);
        soft.assertAll();
    }

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-01")
    @Issue("KAN-6")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"smoke"}, description = "Adding two products shows 2 on the cart badge")
    public void addTwoItemsUpdatesCartBadge() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        inventory.addToCart("Sauce Labs Backpack")
                 .addToCart("Sauce Labs Bike Light");

        assertThat(inventory.cartBadge()).hasText("2");
    }

    // ------------------------------------------------------------------ helpers

    /**
     * The story does not order equal prices, so positions 3 and 4 (the two $15.99 items) may be
     * swapped. Returns the expected list in the tie order the page actually used, so a plain
     * assertEquals still checks every name, every price and every other position exactly.
     */
    private static List<Product> expectedAllowingTie(List<Product> actual, List<Product> expected) {
        List<Product> swapped = new ArrayList<>(expected);
        Collections.swap(swapped, 2, 3);
        return actual.equals(swapped) ? swapped : expected;
    }

    /**
     * Runs a Playwright (retrying) assertion and, if it fails, records the failure in the
     * SoftAssert instead of stopping the test. Nothing is ignored: soft.assertAll() fails the test.
     */
    private static void recordFailure(SoftAssert soft, Runnable playwrightAssertion) {
        try {
            playwrightAssertion.run();
        } catch (AssertionError e) {
            soft.fail(e.getMessage());
        }
    }
}

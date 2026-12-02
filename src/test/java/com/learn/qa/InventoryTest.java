package com.learn.qa;

import com.learn.qa.base.BaseTest;
import com.learn.qa.config.ConfigReader;
import com.learn.qa.data.CartBadgeData;
import com.learn.qa.data.CartBadgeData.RemoveFrom;
import com.learn.qa.data.CartBadgeData.ReturnFromCart;
import com.learn.qa.data.SortData;
import com.learn.qa.pages.BasePage;
import com.learn.qa.pages.CartPage;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.InventoryPage.Product;
import com.learn.qa.pages.LoginPage;
import com.learn.qa.pages.ProductDetailPage;
import com.learn.qa.annotations.TestCaseId;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.LocatorAssertions;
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
import java.util.function.Consumer;
import java.util.regex.Pattern;

import static com.learn.qa.data.CartBadgeData.ALL_PRODUCTS;
import static com.learn.qa.data.CartBadgeData.BACKPACK;
import static com.learn.qa.data.CartBadgeData.BIKE_LIGHT;
import static com.learn.qa.data.CartBadgeData.BOLT_T_SHIRT;
import static com.learn.qa.data.CartBadgeData.FLEECE_JACKET;
import static com.learn.qa.data.CartBadgeData.ONESIE;
import static com.learn.qa.data.CartBadgeData.RED_T_SHIRT;
import static com.learn.qa.data.SortData.HIGH_TO_LOW;
import static com.learn.qa.data.SortData.LOW_TO_HIGH;
import static com.learn.qa.data.SortData.PRICE_HIGH_TO_LOW;
import static com.learn.qa.data.SortData.PRICE_LOW_TO_HIGH;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Feature("Inventory")
public class InventoryTest extends BaseTest {

    private static final String INVENTORY_URL = ConfigReader.get("baseUrl") + "/inventory.html";
    private static final String CART_URL = ConfigReader.get("baseUrl") + "/cart.html";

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

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-02")
    @Issue("KAN-6")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"}, description = "Empty cart shows no badge on the products page")
    public void emptyCartShowsNoBadge() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        assertThat(inventory.items()).hasCount(6);
        assertThat(page()).hasURL(INVENTORY_URL);
        assertThat(inventory.cartLink()).isVisible();
        assertThat(inventory.cartBadge()).hasCount(0);   // absent, not a "0" badge
        assertCartButtons(inventory, List.of(), ALL_PRODUCTS);
    }

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-03")
    @Issue("KAN-6")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"}, description = "Badge counts up one per product, from 1 to all 6")
    public void badgeCountsUpFromOneToSix() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");
        assertThat(inventory.items()).hasCount(6);

        for (int i = 0; i < ALL_PRODUCTS.size(); i++) {
            inventory.addToCart(ALL_PRODUCTS.get(i));
            assertThat(inventory.cartBadge()).hasText(String.valueOf(i + 1));
        }
        assertCartButtons(inventory, ALL_PRODUCTS, List.of());
    }

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-04")
    @Issue("KAN-6")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"}, description = "Same product cannot be counted twice")
    public void sameProductIsCountedOnce() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        inventory.addToCart(ONESIE);

        // Exactly one cart button on the card and it reads "Remove": no "Add to cart" is left.
        assertThat(inventory.cartButton(ONESIE)).hasCount(1);
        assertThat(inventory.cartButton(ONESIE)).hasText("Remove");
        assertThat(inventory.cartBadge()).hasText("1");
    }

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-05")
    @Issue("KAN-6")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"},
          dataProvider = "returnFromCart", dataProviderClass = CartBadgeData.class,
          description = "Badge keeps the count across pages and a reload")
    public void badgeSurvivesNavigationAndReload(String testCase, ReturnFromCart returnMethod) {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");
        inventory.addToCart(BACKPACK).addToCart(BIKE_LIGHT);

        CartPage cart = inventory.openCart();
        assertThat(page()).hasURL(CART_URL);   // first, so the badge below is read on /cart.html
        assertThat(cart.cartBadge()).hasText("2");
        assertThat(cart.items()).hasCount(2);

        page().reload();
        assertThat(page()).hasURL(CART_URL);
        assertThat(cart.cartBadge()).hasText("2");
        assertThat(cart.items()).hasCount(2);

        InventoryPage back = switch (returnMethod) {
            case CONTINUE_SHOPPING -> cart.continueShopping();
            case BROWSER_BACK -> {
                page().goBack();
                yield new InventoryPage(page()).waitForLoad();
            }
        };
        assertThat(page()).hasURL(INVENTORY_URL);
        assertThat(back.cartBadge()).hasText("2");
        assertCartButtons(back, List.of(BACKPACK, BIKE_LIGHT),
                List.of(BOLT_T_SHIRT, FLEECE_JACKET, ONESIE, RED_T_SHIRT));
    }

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-06")
    @Issue("KAN-6")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"},
          dataProvider = "removeOneItem", dataProviderClass = CartBadgeData.class,
          description = "Removing one item decreases the badge by 1 and leaves the others")
    public void removingOneItemDecreasesBadge(String testCase, RemoveFrom where) {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");
        inventory.addToCart(BACKPACK).addToCart(BIKE_LIGHT).addToCart(BOLT_T_SHIRT);
        assertThat(inventory.cartBadge()).hasText("3");   // precondition

        switch (where) {
            case PRODUCTS_PAGE -> {
                inventory.removeFromCart(BIKE_LIGHT);
                assertThat(inventory.cartBadge()).hasText("2");
                assertThat(inventory.cartButton(BIKE_LIGHT)).hasText("Add to cart");
                assertThat(inventory.cartButton(BACKPACK)).hasText("Remove");
                assertThat(inventory.cartButton(BOLT_T_SHIRT)).hasText("Remove");
            }
            case CART_PAGE -> {
                CartPage cart = inventory.openCart();
                assertThat(page()).hasURL(CART_URL);
                cart.removeItem(BIKE_LIGHT);
                assertThat(cart.cartBadge()).hasText("2");
                assertThat(cart.items()).hasCount(2);
                assertThat(cart.itemNames()).hasText(new String[] {BACKPACK, BOLT_T_SHIRT});
            }
            case DETAIL_PAGE -> {
                ProductDetailPage detail = inventory.openDetails(BIKE_LIGHT);
                assertThat(page()).hasURL(Pattern.compile("/inventory-item\\.html\\?id=\\d+$"));
                assertThat(detail.name()).hasText(BIKE_LIGHT);
                detail.removeFromCart();
                assertThat(detail.cartBadge()).hasText("2");
                assertThat(detail.cartButton()).hasText("Add to cart");

                InventoryPage back = detail.backToProducts();
                assertThat(page()).hasURL(INVENTORY_URL);
                assertThat(back.cartBadge()).hasText("2");
                assertThat(back.cartButton(BACKPACK)).hasText("Remove");
                assertThat(back.cartButton(BOLT_T_SHIRT)).hasText("Remove");
            }
        }
    }

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-07")
    @Issue("KAN-6")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"},
          dataProvider = "removeDownToEmpty", dataProviderClass = CartBadgeData.class,
          description = "Removing items one by one down to an empty cart")
    public void removingItemsDownToEmptyHidesBadge(String testCase, RemoveFrom where) {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");
        inventory.addToCart(BACKPACK).addToCart(BIKE_LIGHT).addToCart(ONESIE);
        assertThat(inventory.cartBadge()).hasText("3");   // precondition

        CartPage cart = null;
        BasePage current = inventory;   // the page the removes happen on (badge is in its header)
        Consumer<String> remove;
        if (where == RemoveFrom.CART_PAGE) {
            cart = inventory.openCart();
            assertThat(page()).hasURL(CART_URL);
            current = cart;
            remove = cart::removeItem;
        } else {
            remove = inventory::removeFromCart;
        }

        remove.accept(BACKPACK);
        assertThat(current.cartBadge()).hasText("2");
        remove.accept(BIKE_LIGHT);
        assertThat(current.cartBadge()).hasText("1");
        remove.accept(ONESIE);
        assertThat(current.cartBadge()).hasCount(0);   // 1 -> 0: absent, not a "0" badge

        if (cart == null) {
            assertCartButtons(inventory, List.of(), ALL_PRODUCTS);
        } else {
            assertThat(cart.items()).hasCount(0);
            InventoryPage products = cart.continueShopping();
            assertThat(page()).hasURL(INVENTORY_URL);
            assertThat(products.cartBadge()).hasCount(0);
            assertCartButtons(products, List.of(), ALL_PRODUCTS);
        }
    }

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-08")
    @Issue("KAN-6")
    @Severity(SeverityLevel.MINOR)
    @Test(groups = {"regression"},
          dataProvider = "wellBehavedOtherUsers", dataProviderClass = CartBadgeData.class,
          description = "Badge counts add and remove correctly for other users expected to behave correctly")
    public void badgeCountsForOtherUsers(String testCase, String user, int loginWaitMs) {
        List<String> dialogs = recordDialogs();

        InventoryPage inventory = new LoginPage(page()).login(user, "secret_sauce");
        // Longer wait only for the deliberately slow account, not a longer global timeout. The cards
        // render after the URL changes, so they need the same wait.
        assertThat(page()).hasURL(INVENTORY_URL, new PageAssertions.HasURLOptions().setTimeout(loginWaitMs));
        assertThat(inventory.items()).hasCount(6, new LocatorAssertions.HasCountOptions().setTimeout(loginWaitMs));

        inventory.addToCart(BACKPACK).addToCart(BIKE_LIGHT);
        assertThat(inventory.cartBadge()).hasText("2");
        inventory.removeFromCart(BACKPACK);
        assertThat(inventory.cartBadge()).hasText("1");
        assertThat(inventory.cartButton(BACKPACK)).hasText("Add to cart");
        assertThat(inventory.cartButton(BIKE_LIGHT)).hasText("Remove");
        Assert.assertEquals(List.copyOf(dialogs), List.of(), user + ": dialogs shown during steps 1-4");
    }

    /**
     * TC-KAN-6-09, known-issue check: failures go to defect triage and must stay failing.
     * Gate 1: each click is checked relatively (badge = value before the click +1 / -1, and the
     * clicked card's button flips) with soft assertions, so one failed click does not hide the
     * others. Exact values only at the end states ("6", then no badge). Failed clicks and dialog
     * texts are reported in the assertion messages.
     */
    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-09")
    @Issue("KAN-6")
    @Severity(SeverityLevel.MINOR)
    @Test(groups = {"regression"},
          dataProvider = "knownIssueUsers", dataProviderClass = CartBadgeData.class,
          description = "Known-issue check: badge count for error_user and problem_user")
    public void badgeCountsForKnownIssueUsers(String testCase, String user) {
        List<String> dialogs = recordDialogs();   // registered before any action

        InventoryPage inventory = new LoginPage(page()).login(user, "secret_sauce");
        assertThat(page()).hasURL(INVENTORY_URL);
        assertThat(inventory.items()).hasCount(6);

        SoftAssert soft = new SoftAssert();
        int n = ALL_PRODUCTS.size();

        // Step 1: add all 6 in catalogue order.
        for (int i = 0; i < n; i++) {
            String product = ALL_PRODUCTS.get(i);
            clickAndCheck(soft, dialogs, inventory, user + ", add " + (i + 1) + "/" + n + " '" + product + "'",
                    product, () -> inventory.addToCart(product), +1, "Remove");
        }
        recordFailure(soft, user + ", after all adds: badge should be \"6\"",
                () -> assertThat(inventory.cartBadge()).hasText("6"));

        // Step 2: remove all 6 in the same order.
        for (int i = 0; i < n; i++) {
            String product = ALL_PRODUCTS.get(i);
            clickAndCheck(soft, dialogs, inventory, user + ", remove " + (i + 1) + "/" + n + " '" + product + "'",
                    product, () -> inventory.removeFromCart(product), -1, "Add to cart");
        }
        recordFailure(soft, user + ", after all removes: badge should be absent (no \"0\" badge)",
                () -> assertThat(inventory.cartBadge()).hasCount(0));

        soft.assertTrue(dialogs.isEmpty(), user + ": dialogs shown: " + List.copyOf(dialogs));
        soft.assertAll();
    }

    @TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-10")
    @Issue("KAN-6")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"},
          description = "Add, remove, re-add, remove all, add again keeps the badge exact")
    public void addRemoveReAddCycleKeepsBadgeExact() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        inventory.addToCart(BACKPACK);
        assertThat(inventory.cartBadge()).hasText("1");
        inventory.addToCart(BIKE_LIGHT);
        assertThat(inventory.cartBadge()).hasText("2");
        inventory.removeFromCart(BACKPACK);
        assertThat(inventory.cartBadge()).hasText("1");
        inventory.addToCart(BACKPACK);
        assertThat(inventory.cartBadge()).hasText("2");
        inventory.removeFromCart(BACKPACK);
        assertThat(inventory.cartBadge()).hasText("1");
        inventory.removeFromCart(BIKE_LIGHT);
        assertThat(inventory.cartBadge()).hasCount(0);   // absent, not a "0" badge
        assertCartButtons(inventory, List.of(), ALL_PRODUCTS);

        inventory.addToCart(ONESIE);
        assertThat(inventory.cartBadge()).hasText("1");
        assertCartButtons(inventory, List.of(ONESIE),
                ALL_PRODUCTS.stream().filter(p -> !p.equals(ONESIE)).toList());
    }

    // ------------------------------------------------------------------ helpers

    /** Every listed product's card button reads "Remove" / "Add to cart"; together they must cover all 6. */
    private static void assertCartButtons(InventoryPage inventory, List<String> inCart, List<String> notInCart) {
        Assert.assertEquals(inCart.size() + notInCart.size(), ALL_PRODUCTS.size(),
                "Test data: every product must be listed once");
        for (String product : inCart) {
            assertThat(inventory.cartButton(product)).hasText("Remove");
        }
        for (String product : notInCart) {
            assertThat(inventory.cartButton(product)).hasText("Add to cart");
        }
    }

    /**
     * Playwright silently dismisses native dialogs unless we listen. Register before the actions:
     * every dialog is recorded (type + message) and dismissed so the page stays usable.
     */
    private List<String> recordDialogs() {
        List<String> dialogs = new CopyOnWriteArrayList<>();
        page().onDialog(dialog -> {
            dialogs.add(dialog.type() + ": " + dialog.message());
            dialog.dismiss();
        });
        return dialogs;
    }

    /**
     * TC-KAN-6-09: one click, checked relatively. Reads the badge before the click, then softly checks
     * badge == before + delta and that the card's button reads expectedButton. A click that cannot be
     * done (e.g. the button is missing) is recorded as a failure, never ignored.
     */
    private static void clickAndCheck(SoftAssert soft, List<String> dialogs, InventoryPage inventory,
                                      String step, String product, Runnable click,
                                      int delta, String expectedButton) {
        int before = inventory.cartCount();
        int dialogsBefore = dialogs.size();
        int expected = before + delta;
        try {
            click.run();
        } catch (PlaywrightException e) {
            soft.fail(step + ": click failed: " + firstLine(e.getMessage()));
        }
        recordFailure(soft, step + ": badge should go from " + before + " to " + expected,
                () -> {
                    if (expected == 0) {
                        assertThat(inventory.cartBadge()).hasCount(0);
                    } else {
                        assertThat(inventory.cartBadge()).hasText(String.valueOf(expected));
                    }
                });
        recordFailure(soft, step + ": button should read \"" + expectedButton + "\"",
                () -> assertThat(inventory.cartButton(product)).hasText(expectedButton));
        List<String> newDialogs = List.copyOf(dialogs.subList(dialogsBefore, dialogs.size()));
        soft.assertTrue(newDialogs.isEmpty(), step + ": dialog shown: " + newDialogs);
    }

    /** Playwright wraps errors as "Error {\n  message='...'": report the message line, not "Error {". */
    private static String firstLine(String message) {
        if (message == null) {
            return "";
        }
        return message.lines()
                .filter(line -> line.contains("message="))
                .findFirst()
                .orElse(message.lines().findFirst().orElse(""))
                .trim();
    }

    /** Like recordFailure(soft, assertion), with a context line in front of Playwright's message. */
    private static void recordFailure(SoftAssert soft, String context, Runnable playwrightAssertion) {
        try {
            playwrightAssertion.run();
        } catch (AssertionError e) {
            soft.fail(context + ": " + e.getMessage());
        }
    }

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

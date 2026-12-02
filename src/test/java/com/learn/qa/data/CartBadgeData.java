package com.learn.qa.data;

import org.testng.annotations.DataProvider;

import java.util.List;

/** Products and data rows for KAN-6, cart badge (ai/testcases/KAN-6.md). */
public final class CartBadgeData {

    public static final String BACKPACK = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT = "Sauce Labs Bike Light";
    public static final String BOLT_T_SHIRT = "Sauce Labs Bolt T-Shirt";
    public static final String FLEECE_JACKET = "Sauce Labs Fleece Jacket";
    public static final String ONESIE = "Sauce Labs Onesie";
    public static final String RED_T_SHIRT = "Test.allTheThings() T-Shirt (Red)";

    /** The whole catalogue in the order the cases list it (default "Name (A to Z)" order). */
    public static final List<String> ALL_PRODUCTS =
            List.of(BACKPACK, BIKE_LIGHT, BOLT_T_SHIRT, FLEECE_JACKET, ONESIE, RED_T_SHIRT);

    /** Normal wait for the products page after login; same as defaultTimeoutMs in config.properties. */
    private static final int LOGIN_WAIT_MS = 15_000;
    /** performance_glitch_user logs in slowly on purpose: a longer wait for that row only. */
    private static final int SLOW_LOGIN_WAIT_MS = 45_000;

    /** TC-KAN-6-05: how the shopper goes back from /cart.html to the products page. */
    public enum ReturnFromCart { CONTINUE_SHOPPING, BROWSER_BACK }

    /** Where an item is removed in TC-KAN-6-06 / TC-KAN-6-07. */
    public enum RemoveFrom { PRODUCTS_PAGE, CART_PAGE, DETAIL_PAGE }

    private CartBadgeData() { }

    /** TC-KAN-6-05 rows: { case, returnMethod }. */
    @DataProvider(name = "returnFromCart", parallel = true)
    public static Object[][] returnFromCart() {
        return new Object[][] {
                {"Row A: Continue Shopping", ReturnFromCart.CONTINUE_SHOPPING},
                {"Row B: browser Back",      ReturnFromCart.BROWSER_BACK},
        };
    }

    /** TC-KAN-6-06 rows: { case, where the Bike Light is removed }. */
    @DataProvider(name = "removeOneItem", parallel = true)
    public static Object[][] removeOneItem() {
        return new Object[][] {
                {"Row A: products page card", RemoveFrom.PRODUCTS_PAGE},
                {"Row B: cart line item",     RemoveFrom.CART_PAGE},
                {"Row C: product detail page", RemoveFrom.DETAIL_PAGE},
        };
    }

    /** TC-KAN-6-07 rows: { case, where the items are removed }. */
    @DataProvider(name = "removeDownToEmpty", parallel = true)
    public static Object[][] removeDownToEmpty() {
        return new Object[][] {
                {"Row A: products page cards", RemoveFrom.PRODUCTS_PAGE},
                {"Row B: cart line items",     RemoveFrom.CART_PAGE},
        };
    }

    /** TC-KAN-6-08 rows (users expected to behave correctly): { case, username, loginWaitMs }. */
    @DataProvider(name = "wellBehavedOtherUsers", parallel = true)
    public static Object[][] wellBehavedOtherUsers() {
        return new Object[][] {
                {"performance_glitch_user", "performance_glitch_user", SLOW_LOGIN_WAIT_MS},
                {"visual_user",             "visual_user",             LOGIN_WAIT_MS},
        };
    }

    /** TC-KAN-6-09 rows (known-issue check, failures go to defect triage): { case, username }. */
    @DataProvider(name = "knownIssueUsers", parallel = true)
    public static Object[][] knownIssueUsers() {
        return new Object[][] {
                {"error_user",   "error_user"},
                {"problem_user", "problem_user"},
        };
    }
}

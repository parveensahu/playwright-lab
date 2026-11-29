package com.learn.qa.data;

import com.learn.qa.pages.InventoryPage.Product;
import org.testng.annotations.DataProvider;

import java.util.List;

/** Expected price-sort results and shopper-account rows for KAN-5 (ai/testcases/KAN-5.md). */
public final class SortData {

    public static final String LOW_TO_HIGH = "Price (low to high)";
    public static final String HIGH_TO_LOW = "Price (high to low)";

    /**
     * TC-KAN-5-01 Expected. Positions 3 and 4 (index 2 and 3) are the two $15.99 items,
     * which the story allows in either order.
     */
    public static final List<Product> PRICE_LOW_TO_HIGH = List.of(
            new Product("Sauce Labs Onesie", "$7.99"),
            new Product("Sauce Labs Bike Light", "$9.99"),
            new Product("Sauce Labs Bolt T-Shirt", "$15.99"),
            new Product("Test.allTheThings() T-Shirt (Red)", "$15.99"),
            new Product("Sauce Labs Backpack", "$29.99"),
            new Product("Sauce Labs Fleece Jacket", "$49.99"));

    /** TC-KAN-5-02 Expected. Positions 3 and 4 may again be in either order. */
    public static final List<Product> PRICE_HIGH_TO_LOW = List.of(
            new Product("Sauce Labs Fleece Jacket", "$49.99"),
            new Product("Sauce Labs Backpack", "$29.99"),
            new Product("Sauce Labs Bolt T-Shirt", "$15.99"),
            new Product("Test.allTheThings() T-Shirt (Red)", "$15.99"),
            new Product("Sauce Labs Bike Light", "$9.99"),
            new Product("Sauce Labs Onesie", "$7.99"));

    /** Normal wait for the products page after login; same as defaultTimeoutMs in config.properties. */
    private static final int LOGIN_WAIT_MS = 15_000;
    /** performance_glitch_user logs in slowly on purpose: give only that row a longer wait (review Gap 2). */
    private static final int SLOW_LOGIN_WAIT_MS = 45_000;

    private SortData() { }

    /**
     * TC-KAN-5-05: one row per account AND per sort direction, so a failure in one direction
     * cannot hide the result of the other.
     * Rows: { case, username, sortOption, loginWaitMs }.
     */
    @DataProvider(name = "otherShopperPriceSorts", parallel = true)
    public static Object[][] otherShopperPriceSorts() {
        return new Object[][] {
                {"problem_user, low to high",            "problem_user",            LOW_TO_HIGH, LOGIN_WAIT_MS},
                {"problem_user, high to low",            "problem_user",            HIGH_TO_LOW, LOGIN_WAIT_MS},
                {"performance_glitch_user, low to high", "performance_glitch_user", LOW_TO_HIGH, SLOW_LOGIN_WAIT_MS},
                {"performance_glitch_user, high to low", "performance_glitch_user", HIGH_TO_LOW, SLOW_LOGIN_WAIT_MS},
                {"error_user, low to high",              "error_user",              LOW_TO_HIGH, LOGIN_WAIT_MS},
                {"error_user, high to low",              "error_user",              HIGH_TO_LOW, LOGIN_WAIT_MS},
                {"visual_user, low to high",             "visual_user",             LOW_TO_HIGH, LOGIN_WAIT_MS},
                {"visual_user, high to low",             "visual_user",             HIGH_TO_LOW, LOGIN_WAIT_MS},
        };
    }
}

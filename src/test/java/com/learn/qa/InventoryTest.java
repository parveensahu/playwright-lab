package com.learn.qa;

import com.learn.qa.base.BaseTest;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.LoginPage;
import com.learn.qa.annotations.TestCaseId;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Feature("Inventory")
public class InventoryTest extends BaseTest {

    @TestCaseId(story = "SCRUM-2", testCase = "TC-SCRUM-2-01")
    @Issue("SCRUM-2")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"}, description = "Sorting by price low to high orders products by ascending price")
    public void sortByPriceLowToHigh() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        List<Double> actual = inventory.sortBy("Price (low to high)").prices();

        List<Double> expected = new ArrayList<>(actual);
        Collections.sort(expected);
        Assert.assertEquals(actual, expected, "Prices are not in ascending order");
    }

    @TestCaseId(story = "SCRUM-3", testCase = "TC-SCRUM-3-01")
    @Issue("SCRUM-3")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"smoke"}, description = "Adding two products shows 2 on the cart badge")
    public void addTwoItemsUpdatesCartBadge() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        inventory.addToCart("Sauce Labs Backpack")
                 .addToCart("Sauce Labs Bike Light");

        assertThat(inventory.cartBadge()).hasText("2");
    }
}

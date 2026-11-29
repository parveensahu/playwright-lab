package com.learn.qa;

import com.learn.qa.base.BaseTest;
import com.learn.qa.pages.CheckoutCompletePage;
import com.learn.qa.pages.CheckoutOverviewPage;
import com.learn.qa.pages.LoginPage;
import com.learn.qa.annotations.TestCaseId;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    @TestCaseId(story = "SCRUM-4", testCase = "TC-SCRUM-4-01")
    @Issue("SCRUM-4")
    @Severity(SeverityLevel.BLOCKER)
    @Test(groups = {"smoke"}, description = "Standard user buys two products end to end")
    public void endToEndPurchase() {
        CheckoutOverviewPage overview = new LoginPage(page())
                .login("standard_user", "secret_sauce")
                .addToCart("Sauce Labs Backpack")
                .addToCart("Sauce Labs Bike Light")
                .openCart()
                .checkout()
                .fillDetails("Ada", "Lovelace", "12345")
                .continueToOverview();

        assertThat(overview.items()).hasCount(2);
        assertThat(overview.itemTotal()).hasText("Item total: $39.98");

        CheckoutCompletePage complete = overview.finish();

        assertThat(complete.header()).hasText("Thank you for your order!");
        assertThat(complete.cartBadge()).isHidden();
    }

    @TestCaseId(story = "SCRUM-4", testCase = "TC-SCRUM-4-02")
    @Issue("SCRUM-4")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"}, description = "Checkout requires a first name")
    public void checkoutRequiresFirstName() {
        var info = new LoginPage(page())
                .login("standard_user", "secret_sauce")
                .addToCart("Sauce Labs Backpack")
                .openCart()
                .checkout()
                .fillDetails("", "Lovelace", "12345");
        info.continueToOverview();

        assertThat(info.errorMessage()).containsText("First Name is required");
    }
}

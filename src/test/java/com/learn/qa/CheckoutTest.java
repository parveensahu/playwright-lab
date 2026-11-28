package com.learn.qa;

import com.learn.qa.base.BaseTest;
import com.learn.qa.pages.CheckoutCompletePage;
import com.learn.qa.pages.CheckoutOverviewPage;
import com.learn.qa.pages.LoginPage;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CheckoutTest extends BaseTest {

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

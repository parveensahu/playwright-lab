package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** SauceDemo cart (/cart.html). */
public class CartPage extends BasePage {

    private final Locator items;
    private final Locator checkoutButton;

    public CartPage(Page page) {
        super(page);
        this.items = page.getByTestId("inventory-item");
        this.checkoutButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Checkout"));
    }

    /** Line items in the cart. A Locator, so tests can assert hasCount / containsText. */
    public Locator items() {
        return items;
    }

    public CheckoutInfoPage checkout() {
        checkoutButton.click();
        return new CheckoutInfoPage(page);
    }
}

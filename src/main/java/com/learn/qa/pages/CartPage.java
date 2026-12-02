package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** SauceDemo cart (/cart.html). */
public class CartPage extends BasePage {

    private final Locator items;
    private final Locator itemNames;
    private final Locator checkoutButton;
    private final Locator continueShoppingButton;

    public CartPage(Page page) {
        super(page);
        this.items = page.getByTestId("inventory-item");
        this.itemNames = page.getByTestId("inventory-item-name");
        this.checkoutButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Checkout"));
        this.continueShoppingButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Continue Shopping"));
    }

    /** Line items in the cart. A Locator, so tests can assert hasCount / containsText. */
    public Locator items() {
        return items;
    }

    /** Names of the line items, in cart order. A Locator, so tests can assert hasText(String[]). */
    public Locator itemNames() {
        return itemNames;
    }

    /** Clicks "Remove" on the line item whose text contains productName. Stays on this page. */
    public CartPage removeItem(String productName) {
        items.filter(new Locator.FilterOptions().setHasText(productName))
             .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Remove"))
             .click();
        return this;
    }

    /** Clicks "Continue Shopping" and returns the products page. */
    public InventoryPage continueShopping() {
        continueShoppingButton.click();
        return new InventoryPage(page).waitForLoad();
    }

    /**
     * Waits until the cart page has rendered. The products page also has "inventory-item"
     * cards with "Remove" buttons, so without this a remove could hit the old page.
     */
    CartPage waitForLoad() {
        continueShoppingButton.waitFor();
        return this;
    }

    public CheckoutInfoPage checkout() {
        checkoutButton.click();
        return new CheckoutInfoPage(page);
    }
}

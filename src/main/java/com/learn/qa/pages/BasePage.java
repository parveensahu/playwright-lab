package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Parent of every page object. Holds the Playwright Page and the header elements
 * shared by all logged-in SauceDemo pages. No assertions here: tests assert.
 */
public abstract class BasePage {

    protected final Page page;

    private final Locator cartLink;
    private final Locator cartBadge;

    protected BasePage(Page page) {
        this.page = page;
        // The cart icon has no text or accessible name, so a test id is the best option here.
        this.cartLink = page.getByTestId("shopping-cart-link");
        this.cartBadge = page.getByTestId("shopping-cart-badge");
    }

    /** The red item-count badge. Returned as a Locator so tests can use retrying assertions. */
    public Locator cartBadge() {
        return cartBadge;
    }

    /** Clicks the cart icon in the header. Available from every logged-in page. */
    public CartPage openCart() {
        cartLink.click();
        return new CartPage(page);
    }
}

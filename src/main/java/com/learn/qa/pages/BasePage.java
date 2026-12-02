package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/**
 * Parent of every page object. Holds the Playwright Page and the header elements
 * shared by all logged-in SauceDemo pages. No assertions here: tests assert.
 */
public abstract class BasePage {

    /** Accessible name of a product's cart button in either state (products and detail page). */
    protected static final Pattern CART_BUTTON_LABEL = Pattern.compile("^(Add to cart|Remove)$");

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

    /** The cart icon in the header. A Locator, so tests can assert it is visible. */
    public Locator cartLink() {
        return cartLink;
    }

    /**
     * The number currently shown on the badge, read once (no waiting): 0 when the badge is absent.
     * Data for tests that compare "before" and "after" a click; assert live state with cartBadge().
     */
    public int cartCount() {
        return cartBadge.count() == 0 ? 0 : Integer.parseInt(cartBadge.textContent().trim());
    }

    /** Clicks the cart icon in the header. Available from every logged-in page. */
    public CartPage openCart() {
        cartLink.click();
        return new CartPage(page).waitForLoad();
    }
}

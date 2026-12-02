package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** SauceDemo product detail page (/inventory-item.html?id=N). Roles checked on the live page. */
public class ProductDetailPage extends BasePage {

    private final Locator name;
    private final Locator cartButton;
    private final Locator removeButton;
    private final Locator backToProductsButton;

    public ProductDetailPage(Page page) {
        super(page);
        // The product name is a plain text element with no role, so a test id is the best option.
        this.name = page.getByTestId("inventory-item-name");
        this.cartButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(CART_BUTTON_LABEL));
        this.removeButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Remove"));
        this.backToProductsButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Back to products"));
    }

    /**
     * Waits until the detail page has rendered. After clicking a product name the URL changes
     * before the products list is replaced, so page-wide locators could still see 6 products.
     */
    ProductDetailPage waitForLoad() {
        backToProductsButton.waitFor();
        return this;
    }

    /** The product's name. A Locator, so tests can check they are on the right product. */
    public Locator name() {
        return name;
    }

    /** The cart button, whichever label it has now ("Add to cart" or "Remove"). */
    public Locator cartButton() {
        return cartButton;
    }

    /** Clicks "Remove". Stays on this page. */
    public ProductDetailPage removeFromCart() {
        removeButton.click();
        return this;
    }

    /** Clicks "Back to products" and returns the products page. */
    public InventoryPage backToProducts() {
        backToProductsButton.click();
        return new InventoryPage(page).waitForLoad();
    }
}

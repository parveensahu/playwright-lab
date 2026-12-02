package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.List;

/** SauceDemo product list (/inventory.html). */
public class InventoryPage extends BasePage {

    private final Locator items;
    private final Locator itemNames;
    private final Locator itemPrices;
    private final Locator sortDropdown;
    private final Locator activeSortLabel;

    /** One product card as shown on screen: its name and its price text (e.g. "$7.99"), read from the same card. */
    public record Product(String name, String price) { }

    public InventoryPage(Page page) {
        super(page);
        this.items = page.getByTestId("inventory-item");
        this.itemNames = page.getByTestId("inventory-item-name");
        this.itemPrices = page.getByTestId("inventory-item-price");
        // The <select> is a combobox with the accessible name "Sort products" (checked on the live page).
        this.sortDropdown = page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Sort products"));
        // The visible text of the active sort ("Price (low to high)"). A plain <span> with no role or name.
        this.activeSortLabel = page.getByTestId("active-option");
    }

    /** The label showing the active sort option. A Locator, so tests can use retrying assertions. */
    public Locator activeSortLabel() {
        return activeSortLabel;
    }

    /** All product cards. A Locator, so tests can assert e.g. hasCount(6). */
    public Locator items() {
        return items;
    }

    /** Clicks "Add to cart" on the card whose text contains productName. Stays on this page. */
    public InventoryPage addToCart(String productName) {
        card(productName)
             .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add to cart"))
             .click();
        return this;
    }

    /** Clicks "Remove" on the card whose text contains productName. Stays on this page. */
    public InventoryPage removeFromCart(String productName) {
        card(productName)
             .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Remove"))
             .click();
        return this;
    }

    /**
     * The card's cart button, whichever label it has now ("Add to cart" or "Remove").
     * A Locator, so tests can assert its text and that there is exactly one.
     * (Each card also has two "View details for ..." buttons, hence the exact-label pattern.)
     */
    public Locator cartButton(String productName) {
        return card(productName).getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(CART_BUTTON_LABEL));
    }

    /** Clicks the product name on its card and returns the detail page (/inventory-item.html?id=N). */
    public ProductDetailPage openDetails(String productName) {
        card(productName).getByTestId("inventory-item-name").click();
        return new ProductDetailPage(page).waitForLoad();
    }

    /**
     * Waits until the products page has rendered (the sort dropdown exists only here). Use after
     * navigating back to it, e.g. browser Back: the cart page also has "inventory-item" elements.
     */
    public InventoryPage waitForLoad() {
        sortDropdown.waitFor();
        return this;
    }

    private Locator card(String productName) {
        return items.filter(new Locator.FilterOptions().setHasText(productName));
    }

    /**
     * Sorts the list. Accepts the visible label ("Price (low to high)") or the option value ("lohi").
     * Labels: "Name (A to Z)", "Name (Z to A)", "Price (low to high)", "Price (high to low)".
     */
    public InventoryPage sortBy(String option) {
        sortDropdown.selectOption(option);
        return this;
    }

    /** Product names in on-screen order. Data for the test to compute with, so a List is fine. */
    public List<String> productNames() {
        items.first().waitFor();   // allTextContents() does not wait, so make sure the list has rendered
        return itemNames.allTextContents();
    }

    /**
     * Every product card in on-screen order, with name and price read from the SAME card,
     * so a bug that moves prices without their names is visible. Data for the test to compare.
     */
    public List<Product> products() {
        items.first().waitFor();   // all() does not wait, so make sure the list has rendered
        return items.all().stream()
                .map(card -> new Product(
                        card.getByTestId("inventory-item-name").textContent().trim(),
                        card.getByTestId("inventory-item-price").textContent().trim()))
                .toList();
    }

    /** Prices in on-screen order, e.g. "$29.99" -> 29.99. */
    public List<Double> prices() {
        items.first().waitFor();
        return itemPrices.allTextContents().stream()
                .map(text -> Double.parseDouble(text.replace("$", "").trim()))
                .toList();
    }
}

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

    public InventoryPage(Page page) {
        super(page);
        this.items = page.getByTestId("inventory-item");
        this.itemNames = page.getByTestId("inventory-item-name");
        this.itemPrices = page.getByTestId("inventory-item-price");
        // A <select> has role "combobox", but SauceDemo gives it no accessible name, so use its test id.
        this.sortDropdown = page.getByTestId("product-sort-container");
    }

    /** All product cards. A Locator, so tests can assert e.g. hasCount(6). */
    public Locator items() {
        return items;
    }

    /** Clicks "Add to cart" on the card whose text contains productName. Stays on this page. */
    public InventoryPage addToCart(String productName) {
        items.filter(new Locator.FilterOptions().setHasText(productName))
             .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add to cart"))
             .click();
        return this;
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

    /** Prices in on-screen order, e.g. "$29.99" -> 29.99. */
    public List<Double> prices() {
        items.first().waitFor();
        return itemPrices.allTextContents().stream()
                .map(text -> Double.parseDouble(text.replace("$", "").trim()))
                .toList();
    }
}

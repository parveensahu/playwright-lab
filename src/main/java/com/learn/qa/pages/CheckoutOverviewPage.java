package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** Checkout step two: order summary (/checkout-step-two.html). */
public class CheckoutOverviewPage extends BasePage {

    private final Locator items;
    private final Locator itemTotal;
    private final Locator total;
    private final Locator finishButton;

    public CheckoutOverviewPage(Page page) {
        super(page);
        this.items = page.getByTestId("inventory-item");
        this.itemTotal = page.getByTestId("subtotal-label");   // "Item total: $39.98"
        this.total = page.getByTestId("total-label");          // "Total: $43.18" (incl. tax)
        this.finishButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Finish"));
    }

    public Locator items() {
        return items;
    }

    public Locator itemTotal() {
        return itemTotal;
    }

    public Locator total() {
        return total;
    }

    public CheckoutCompletePage finish() {
        finishButton.click();
        return new CheckoutCompletePage(page);
    }
}

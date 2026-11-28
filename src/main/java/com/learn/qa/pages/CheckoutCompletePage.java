package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Order confirmation (/checkout-complete.html). */
public class CheckoutCompletePage extends BasePage {

    private final Locator header;

    public CheckoutCompletePage(Page page) {
        super(page);
        this.header = page.getByTestId("complete-header");   // "Thank you for your order!"
    }

    public Locator header() {
        return header;
    }
}

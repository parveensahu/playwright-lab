package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** Checkout step one: buyer details (/checkout-step-one.html). */
public class CheckoutInfoPage extends BasePage {

    private final Locator firstName;
    private final Locator lastName;
    private final Locator postalCode;
    private final Locator continueButton;
    private final Locator errorMessage;

    public CheckoutInfoPage(Page page) {
        super(page);
        this.firstName = page.getByPlaceholder("First Name");
        this.lastName = page.getByPlaceholder("Last Name");
        this.postalCode = page.getByPlaceholder("Zip/Postal Code");
        this.continueButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Continue"));
        this.errorMessage = page.getByTestId("error");
    }

    public CheckoutInfoPage fillDetails(String first, String last, String zip) {
        firstName.fill(first);
        lastName.fill(last);
        postalCode.fill(zip);
        return this;
    }

    /** Submits the form. With missing details the browser stays here: assert on errorMessage(). */
    public CheckoutOverviewPage continueToOverview() {
        continueButton.click();
        return new CheckoutOverviewPage(page);
    }

    /** Validation error, e.g. "Error: First Name is required". */
    public Locator errorMessage() {
        return errorMessage;
    }
}

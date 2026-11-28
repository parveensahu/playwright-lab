package com.learn.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** SauceDemo login screen (the base URL). */
public class LoginPage extends BasePage {

    private final Locator username;
    private final Locator password;
    private final Locator loginButton;
    private final Locator errorMessage;

    public LoginPage(Page page) {
        super(page);
        this.username = page.getByPlaceholder("Username");
        this.password = page.getByPlaceholder("Password");
        this.loginButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
        this.errorMessage = page.getByRole(AriaRole.ALERT);
    }

    /**
     * Submits the login form and returns the page a successful login lands on.
     * For a failed login (e.g. locked_out_user) the browser stays here: keep using this
     * LoginPage and assert on errorMessage().
     */
    public InventoryPage login(String user, String pass) {
        username.fill(user);
        password.fill(pass);
        loginButton.click();
        return new InventoryPage(page);
    }

    /** The red error banner. A Locator, so tests can use retrying assertions. */
    public Locator errorMessage() {
        return errorMessage;
    }
}

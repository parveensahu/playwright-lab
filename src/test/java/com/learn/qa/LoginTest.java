package com.learn.qa;

import com.learn.qa.base.BaseTest;
import com.learn.qa.config.ConfigReader;
import com.learn.qa.data.LoginData;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.LoginPage;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginTest extends BaseTest {

    @Test(groups = {"smoke"}, description = "Valid user lands on the product list")
    public void validLoginShowsProducts() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        assertThat(page()).hasURL(ConfigReader.get("baseUrl") + "/inventory.html");
        assertThat(inventory.items()).hasCount(6);
    }

    @Test(groups = {"regression"},
          dataProvider = "invalidLogins", dataProviderClass = LoginData.class,
          description = "Invalid credentials show the right error and stay on the login page")
    public void invalidLoginShowsError(String testCase, String user, String pass, String expectedError) {
        LoginPage loginPage = new LoginPage(page());
        loginPage.login(user, pass);

        assertThat(loginPage.errorMessage()).containsText(expectedError);
    }
}

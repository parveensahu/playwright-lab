package com.learn.qa;

import com.learn.qa.base.BaseTest;
import com.learn.qa.config.ConfigReader;
import com.learn.qa.data.LoginData;
import com.learn.qa.pages.InventoryPage;
import com.learn.qa.pages.LoginPage;
import com.learn.qa.annotations.TestCaseId;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Feature("Login")
public class LoginTest extends BaseTest {

    @TestCaseId(story = "SCRUM-1", testCase = "TC-SCRUM-1-01")
    @Issue("SCRUM-1")
    @Severity(SeverityLevel.BLOCKER)
    @Test(groups = {"smoke"}, description = "Valid user lands on the product list")
    public void validLoginShowsProducts() {
        InventoryPage inventory = new LoginPage(page()).login("standard_user", "secret_sauce");

        assertThat(page()).hasURL(ConfigReader.get("baseUrl") + "/inventory.html");
        assertThat(inventory.items()).hasCount(6);
    }

    @TestCaseId(story = "SCRUM-1", testCase = "TC-SCRUM-1-02")
    @Issue("SCRUM-1")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"},
          dataProvider = "invalidLogins", dataProviderClass = LoginData.class,
          description = "Invalid credentials show the right error and stay on the login page")
    public void invalidLoginShowsError(String testCase, String user, String pass, String expectedError) {
        LoginPage loginPage = new LoginPage(page());
        loginPage.login(user, pass);

        assertThat(loginPage.errorMessage()).containsText(expectedError);
    }
}

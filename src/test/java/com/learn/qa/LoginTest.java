package com.learn.qa;
import com.learn.qa.base.BaseTest;
import com.learn.qa.config.ConfigReader;

import org.testng.annotations.*;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginTest extends BaseTest{

    @Test(groups = {"smoke"}, description = "Valid user lands on the product list")
    public void validLoginShowsProducts(){
        page().getByPlaceholder("Username").fill("standard_user");
        page().getByPlaceholder("Password").fill("secret_sauce");
        page().getByTestId("login-button").click();

        assertThat(page()).hasURL(ConfigReader.get("baseUrl") + "/inventory.html");
        assertThat(page().getByTestId("inventory-item")).hasCount(6);
    } 

    @Test(groups = {"regression"}, description = "Error show to locked out user")
    public void lockedOutUserSeesError(){
        page().getByPlaceholder("Username").fill("locked_out_user");
        page().getByPlaceholder("Password").fill("secret_sauce");
        page().getByTestId("login-button").click();
        assertThat(page().getByRole(AriaRole.ALERT)).containsText("Epic sadface: Sorry, this user has been locked out.");
    } 
    
}

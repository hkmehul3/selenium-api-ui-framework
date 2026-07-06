package com.framework.tests.ui;

import com.framework.base.BaseTest;
import com.framework.config.ConfigReader;
import com.framework.pages.InventoryPage;
import com.framework.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Sample UI test suite demonstrating the Page Object Model against
 * https://www.saucedemo.com (a public demo site). Point ui.base.url in
 * config-*.properties at your own application and swap the locators in
 * LoginPage/InventoryPage to reuse this pattern. Groups mirror the API
 * suite so CI can run a "smoke" subset per commit and full "regression" on demand.
 */
public class LoginTest extends BaseTest {

    @Test(description = "Valid credentials should land the user on the inventory page",
            groups = {"smoke", "regression"})
    public void validLogin_navigatesToInventoryPage() {
        LoginPage loginPage = new LoginPage(driver);
        InventoryPage inventoryPage = loginPage
                .enterUsername(ConfigReader.get("ui.username"))
                .enterPassword(ConfigReader.get("ui.password"))
                .clickLogin();

        Assert.assertTrue(inventoryPage.isLoaded(), "Inventory page did not load");
        Assert.assertEquals(inventoryPage.getPageTitle(), "Products");
        Assert.assertTrue(inventoryPage.getItemCount() > 0, "Expected at least one product to be listed");
    }

    @Test(description = "Invalid credentials should show an error message", groups = {"regression"})
    public void invalidLogin_showsErrorMessage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("invalid_user", "wrong_password");

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected an error message to be shown");
        Assert.assertTrue(
                loginPage.getErrorText().contains("Username and password do not match"),
                "Unexpected error text: " + loginPage.getErrorText());
    }
}

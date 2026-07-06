package com.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Page Object for the product listing screen shown after a successful login.
 */
public class InventoryPage extends BasePage {

    private final By pageTitle = By.className("title");
    private final By inventoryItems = By.className("inventory_item");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public String getPageTitle() {
        return textOf(pageTitle);
    }

    public int getItemCount() {
        return driver.findElements(inventoryItems).size();
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle);
    }
}

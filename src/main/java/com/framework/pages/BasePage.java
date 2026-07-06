package com.framework.pages;

import com.framework.config.ConfigReader;
import com.framework.exceptions.ElementInteractionException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Every Page Object extends this. It centralizes explicit waits so
 * individual page classes stay focused on locators and business actions,
 * not Selenium plumbing. Interaction failures are wrapped in
 * {@link ElementInteractionException} so a failed test points straight at
 * "what page, what locator, what action" instead of a bare Selenium stack trace.
 */
public abstract class BasePage {

    private static final Logger log = LogManager.getLogger(BasePage.class);

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")));
    }

    protected WebElement waitVisible(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw new ElementInteractionException(
                    "Element not visible after " + ConfigReader.get("explicit.wait.seconds")
                            + "s: " + locator, e);
        }
    }

    protected WebElement waitClickable(By locator) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            throw new ElementInteractionException(
                    "Element not clickable after " + ConfigReader.get("explicit.wait.seconds")
                            + "s: " + locator, e);
        }
    }

    protected void click(By locator) {
        log.debug("Clicking element: {}", locator);
        waitClickable(locator).click();
    }

    protected void type(By locator, String text) {
        log.debug("Typing into element: {}", locator);
        WebElement el = waitVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected String textOf(By locator) {
        return waitVisible(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void open(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
    }
}

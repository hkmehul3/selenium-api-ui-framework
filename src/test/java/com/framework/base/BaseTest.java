package com.framework.base;

import com.framework.config.ConfigReader;
import com.framework.factory.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Every UI test class extends this. It owns the WebDriver lifecycle;
 * reporting and screenshot capture on failure are handled centrally by
 * {@link com.framework.listeners.TestExecutionListener} so test classes
 * stay focused on business flows, not plumbing.
 */
public abstract class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverManager.getDriver();
        driver.manage().window().maximize();
        String baseUrl = ConfigReader.get("ui.base.url");
        log.info("Opening base URL: {}", baseUrl);
        driver.get(baseUrl);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }
}

package com.framework.factory;

import com.framework.config.ConfigReader;
import com.framework.exceptions.FrameworkException;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/**
 * Creates WebDriver instances for local runs or a remote Selenium Grid,
 * based purely on config — nothing in test code needs to know which one
 * it's getting. This is what lets the same suite run on a laptop during
 * development and on a Grid/cloud provider in CI without code changes.
 *
 * <p>Thread-safety is handled by {@link com.framework.factory.DriverManager},
 * which wraps this factory in a ThreadLocal for parallel execution.
 */
public final class BrowserFactory {

    private static final Logger log = LogManager.getLogger(BrowserFactory.class);

    private BrowserFactory() {
    }

    public static WebDriver createDriver() {
        String browser = ConfigReader.get("browser", "chrome").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");
        boolean useGrid = ConfigReader.getBoolean("remote.grid.enabled");

        log.info("Creating '{}' driver (headless={}, grid={})", browser, headless, useGrid);

        WebDriver driver = useGrid
                ? createRemoteDriver(browser, headless)
                : createLocalDriver(browser, headless);

        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(ConfigReader.getInt("implicit.wait.seconds")));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(ConfigReader.getInt("page.load.timeout.seconds")));

        return driver;
    }

    private static WebDriver createLocalDriver(String browser, boolean headless) {
        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                return new FirefoxDriver(firefoxOptions(headless));
            case "edge":
                WebDriverManager.edgedriver().setup();
                return new EdgeDriver(edgeOptions(headless));
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver(chromeOptions(headless));
        }
    }

    private static WebDriver createRemoteDriver(String browser, boolean headless) {
        String gridUrl = ConfigReader.get("remote.grid.url");
        try {
            var capabilities = switch (browser) {
                case "firefox" -> firefoxOptions(headless);
                case "edge" -> edgeOptions(headless);
                default -> chromeOptions(headless);
            };
            return new RemoteWebDriver(URI.create(gridUrl).toURL(), capabilities);
        } catch (MalformedURLException e) {
            throw new FrameworkException("Invalid Selenium Grid URL: " + gridUrl, e);
        }
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) options.addArguments("--headless=new");
        options.addArguments(
                "--remote-allow-origins=*",
                "--window-size=1920,1080",
                "--no-sandbox",
                "--disable-dev-shm-usage");
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) options.addArguments("-headless");
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) options.addArguments("--headless=new");
        return options;
    }
}

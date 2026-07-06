package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

/**
 * Captures screenshots both as PNG files (for archiving/CI artifacts) and
 * as base64 strings (for embedding directly into the ExtentReports HTML,
 * so the report is self-contained and doesn't depend on relative file paths).
 */
public final class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR = "target/screenshots";

    private ScreenshotUtil() {
    }

    public static String captureBase64(WebDriver driver) {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.warn("Failed to capture base64 screenshot: {}", e.getMessage());
            return null;
        }
    }

    public static String captureToFile(WebDriver driver, String testName) {
        try {
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = testName + "_" + timestamp + ".png";
            Path destination = Paths.get(SCREENSHOT_DIR, fileName);
            Files.copy(src.toPath(), destination);
            return destination.toString();
        } catch (IOException e) {
            log.warn("Failed to save screenshot to file: {}", e.getMessage());
            return null;
        }
    }
}

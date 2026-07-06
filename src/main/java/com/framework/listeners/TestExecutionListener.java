package com.framework.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.framework.factory.DriverManager;
import com.framework.reports.ExtentManager;
import com.framework.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Central TestNG listener wired via testng.xml. Responsibilities:
 * <ul>
 *   <li>Starts/stops an ExtentTest per test method so the HTML report
 *       mirrors the actual TestNG run, including retries.</li>
 *   <li>On failure, grabs a screenshot (if a WebDriver is active for
 *       this thread) and embeds it directly in the report.</li>
 *   <li>Logs every outcome through log4j2 so CI console output and the
 *       HTML report tell the same story.</li>
 * </ul>
 */
public class TestExecutionListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestExecutionListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("=== Starting test suite: {} ===", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription() != null
                ? result.getMethod().getDescription()
                : testName;
        ExtentManager.startTest(testName, description);
        log.info("Starting test: {}", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = ExtentManager.getCurrentTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed");
        }
        log.info("PASSED: {}", result.getMethod().getMethodName());
        ExtentManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentManager.getCurrentTest();
        String testName = result.getMethod().getMethodName();
        log.error("FAILED: {} — {}", testName, result.getThrowable() != null
                ? result.getThrowable().getMessage() : "no exception captured");

        if (test != null) {
            test.log(Status.FAIL, result.getThrowable());
            attachScreenshotIfAvailable(test, testName);
        }
        ExtentManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentManager.getCurrentTest();
        if (test != null) {
            test.log(Status.SKIP, result.getThrowable() != null
                    ? result.getThrowable().getMessage() : "Test skipped");
        }
        log.warn("SKIPPED: {}", result.getMethod().getMethodName());
        ExtentManager.removeTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("=== Finished test suite: {} ===", context.getName());
        ExtentManager.flush();
    }

    /**
     * Only UI tests have a live WebDriver on this thread; API-only tests
     * simply won't produce a screenshot here, which is expected.
     */
    private void attachScreenshotIfAvailable(ExtentTest test, String testName) {
        try {
            WebDriver driver = DriverManager.getDriver();
            String base64Screenshot = ScreenshotUtil.captureBase64(driver);
            if (base64Screenshot != null) {
                test.fail("Screenshot on failure",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build());
            }
            ScreenshotUtil.captureToFile(driver, testName);
        } catch (Exception e) {
            log.debug("No active WebDriver for '{}' — skipping screenshot (likely an API test)", testName);
        }
    }
}

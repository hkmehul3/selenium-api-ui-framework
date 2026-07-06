package com.framework.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.framework.config.ConfigReader;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

/**
 * Owns a single ExtentReports instance for the whole test run, and hands
 * out a per-thread {@link ExtentTest} node so parallel UI/API tests each
 * log to their own row in the report instead of clobbering each other.
 */
public final class ExtentManager {

    private static final String REPORT_DIR = "target/extent-reports";
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            extentReports = createInstance();
        }
        return extentReports;
    }

    private static ExtentReports createInstance() {
        new File(REPORT_DIR).mkdirs();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportPath = REPORT_DIR + "/report_" + timestamp + ".html";

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle("Test Automation Report");
        sparkReporter.config().setReportName("UI + API Test Results");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        extent.setSystemInfo("Environment", ConfigReader.getActiveEnvironment().toString());
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        return extent;
    }

    public static void startTest(String testName, String description) {
        ExtentTest test = getInstance().createTest(testName, description);
        CURRENT_TEST.set(test);
    }

    public static ExtentTest getCurrentTest() {
        return CURRENT_TEST.get();
    }

    public static void removeTest() {
        CURRENT_TEST.remove();
    }

    public static void flush() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }
}

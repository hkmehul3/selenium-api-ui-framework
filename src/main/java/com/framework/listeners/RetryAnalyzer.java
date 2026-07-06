package com.framework.listeners;

import com.framework.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to {@code retry.max.count} times (per environment
 * config) before letting it count as a real failure. This absorbs one-off
 * flakiness (a slow network blip, a race in page load) without masking
 * genuinely broken functionality — it still fails after the configured
 * number of attempts.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);
    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        int maxRetries = ConfigReader.getInt("retry.max.count");
        if (attempt < maxRetries) {
            attempt++;
            log.warn("Retrying '{}' — attempt {} of {}",
                    result.getMethod().getMethodName(), attempt, maxRetries);
            return true;
        }
        return false;
    }
}

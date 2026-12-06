package com.haipham.automation.listeners;

import com.haipham.automation.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test up to "retry.count" times (config.properties) to absorb flaky
 * network/browser issues on a public website. Real bugs still fail on every attempt.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);
    private final int maxRetries = ConfigReader.getInt("retry.count");
    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt < maxRetries) {
            attempt++;
            log.warn("Retrying {} (attempt {}/{})", result.getMethod().getMethodName(), attempt, maxRetries);
            return true;
        }
        return false;
    }
}

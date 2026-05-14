package com.cts.mfrp.auction.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * TestNG IRetryAnalyzer that automatically re-runs failed tests up to MAX_RETRY times.
 * Attach via @Test(retryAnalyzer = RetryAnalyzer.class) or through the listener.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger logger = LogManager.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRY = 2;
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            logger.warn("Retrying test '{}' - attempt {}/{}",
                    result.getMethod().getMethodName(), retryCount, MAX_RETRY);
            return true;
        }
        logger.error("Test '{}' failed after {} retries",
                result.getMethod().getMethodName(), MAX_RETRY);
        return false;
    }
}

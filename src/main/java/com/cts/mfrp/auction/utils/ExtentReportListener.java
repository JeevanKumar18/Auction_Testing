package com.cts.mfrp.auction.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG ITestListener that hooks into the test lifecycle to populate
 * ExtentReports with pass/fail/skip status and failure screenshots.
 */
public class ExtentReportListener implements ITestListener {

    private static final Logger logger = LogManager.getLogger(ExtentReportListener.class);
    private static ExtentReports extentReports;

    @Override
    public void onStart(ITestContext context) {
        extentReports = ExtentManager.getInstance();
        logger.info("Test suite started: {}", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();

        ExtentTest test = extentReports.createTest(testName, description);
        ExtentManager.setTest(test);

        String[] groups = result.getMethod().getGroups();
        for (String group : groups) {
            test.assignCategory(group);
        }
        logger.info("Test started: {}", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().log(Status.PASS,
                "Test PASSED: " + result.getMethod().getMethodName());
        logger.info("Test PASSED: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        ExtentTest test = ExtentManager.getTest();
        test.log(Status.FAIL, "Test FAILED: " + testName);
        test.log(Status.FAIL, result.getThrowable());

        // Capture screenshot on failure
        try {
            String screenshotPath = ScreenshotUtils.captureScreenshot(testName);
            test.addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
        } catch (Exception e) {
            logger.warn("Could not capture screenshot for {}: {}", testName, e.getMessage());
        }
        logger.error("Test FAILED: {} - {}", testName, result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentManager.getTest().log(Status.SKIP,
                "Test SKIPPED: " + result.getMethod().getMethodName());
        if (result.getThrowable() != null) {
            ExtentManager.getTest().log(Status.SKIP, result.getThrowable());
        }
        logger.warn("Test SKIPPED: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flushReports();
        ExtentManager.removeTest();
        logger.info("Test suite finished. Report: {}", "test-output/reports/ExtentReport.html");
    }
}

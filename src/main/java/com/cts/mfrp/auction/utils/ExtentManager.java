package com.cts.mfrp.auction.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.cts.mfrp.auction.constants.AppConstants;

/**
 * Manages a single ExtentReports instance and per-thread ExtentTest objects
 * for thread-safe parallel test reporting.
 */
public class ExtentManager {

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ExtentManager() {}

    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(AppConstants.EXTENT_REPORT_PATH);
            sparkReporter.config().setDocumentTitle("AuctionSabha Test Report");
            sparkReporter.config().setReportName("Selenium Automation Report");
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setEncoding("UTF-8");
            sparkReporter.config().setTimeStampFormat("dd MMM yyyy HH:mm:ss");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("Project",       "AuctionSabha Automation");
            extentReports.setSystemInfo("Environment",   System.getProperty("env", "default"));
            extentReports.setSystemInfo("Browser",       ConfigReader.getBrowser());
            extentReports.setSystemInfo("Base URL",      ConfigReader.getBaseUrl());
            extentReports.setSystemInfo("Java Version",  System.getProperty("java.version"));
        }
        return extentReports;
    }

    public static void setTest(ExtentTest test) {
        extentTest.set(test);
    }

    public static ExtentTest getTest() {
        return extentTest.get();
    }

    public static void removeTest() {
        extentTest.remove();
    }

    public static void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }
}

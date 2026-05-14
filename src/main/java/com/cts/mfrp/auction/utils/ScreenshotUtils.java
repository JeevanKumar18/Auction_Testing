package com.cts.mfrp.auction.utils;

import com.cts.mfrp.auction.base.BaseTest;
import com.cts.mfrp.auction.constants.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility for capturing screenshots using Selenium's TakesScreenshot interface.
 * Uses JavascriptExecutor-based approach as an advanced technique fallback.
 */
public class ScreenshotUtils {

    private static final Logger logger = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {}

    /**
     * Captures a screenshot and saves to test-output/screenshots/.
     * @return absolute path to the saved screenshot file
     */
    public static String captureScreenshot(String testName) {
        WebDriver driver = BaseTest.getDriver();
        if (driver == null) {
            logger.warn("Driver is null, cannot capture screenshot");
            return "";
        }
        try {
            new File(AppConstants.SCREENSHOT_PATH).mkdirs();
            String timestamp = LocalDateTime.now().format(FORMATTER);
            String fileName  = AppConstants.SCREENSHOT_PATH + testName + "_" + timestamp + ".png";

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), Paths.get(fileName));
            logger.info("Screenshot saved: {}", fileName);
            return new File(fileName).getAbsolutePath();
        } catch (IOException e) {
            logger.error("Failed to save screenshot: {}", e.getMessage());
            return "";
        }
    }

    /** Returns screenshot as Base64 for embedding in reports. */
    public static String captureScreenshotAsBase64() {
        WebDriver driver = BaseTest.getDriver();
        if (driver == null) return "";
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }
}

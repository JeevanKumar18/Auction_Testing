package com.cts.mfrp.auction.pages;

import com.cts.mfrp.auction.constants.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for the Verifier Dashboard (http://localhost:4200/verifier).
 *
 * Demonstrates:
 *  - Finding dynamic list elements
 *  - Stale element handling pattern
 *  - JavascriptExecutor click fallback
 */
public class VerifierPage {

    private static final Logger logger = LogManager.getLogger(VerifierPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Page elements
    // -----------------------------------------------------------------------

    // Refresh button — xpath with partial text
    @FindBy(xpath = "//button[contains(text(),'Refresh')]")
    private WebElement refreshButton;

    // All pending product rows
    @FindBy(xpath = "//div[contains(@class,'card') or contains(@class,'product-row') or contains(@class,'pending-item')]")
    private List<WebElement> pendingProductCards;

    // Approve buttons — demonstrates partial-class CSS selector
    @FindBy(css = "button.btn-success")
    private List<WebElement> approveButtons;

    // Reject buttons
    @FindBy(css = "button.btn-danger")
    private List<WebElement> rejectButtons;

    // Remarks textarea (rows="3")
    @FindBy(css = "textarea[rows='3']")
    private List<WebElement> remarksTextareas;

    // Check Authenticity button
    @FindBy(css = "button.btn-outline-dark")
    private List<WebElement> checkAuthenticityButtons;

    // View Image button
    @FindBy(css = "button.btn-outline-secondary")
    private List<WebElement> viewImageButtons;

    // Toast / notification
    @FindBy(xpath = "//div[contains(@class,'toast') or contains(@class,'alert')]")
    private WebElement toastMessage;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public VerifierPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Navigation
    // -----------------------------------------------------------------------

    public void navigateToVerifierDashboard() {
        driver.get(AppConstants.VERIFIER_URL);
        wait.until(ExpectedConditions.urlContains("/verifier"));
        logger.info("Navigated to Verifier Dashboard");
    }

    // -----------------------------------------------------------------------
    // Actions
    // -----------------------------------------------------------------------

    public void clickRefresh() {
        wait.until(ExpectedConditions.elementToBeClickable(refreshButton));
        refreshButton.click();
        logger.info("Clicked Refresh on Verifier Dashboard");
    }

    /**
     * Enters a remark in the Nth product's remarks field.
     * @param index 0-based index of the product
     * @param remark text to enter
     */
    public void enterRemark(int index, String remark) {
        wait.until(ExpectedConditions.visibilityOfAllElements(remarksTextareas));
        WebElement textarea = remarksTextareas.get(index);
        textarea.clear();
        textarea.sendKeys(remark);
        logger.info("Entered remark for product[{}]: {}", index, remark);
    }

    /**
     * Approves the Nth pending product.
     * Uses stale element re-fetch to handle dynamic DOM updates.
     */
    public void approveProduct(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(approveButtons));
        try {
            approveButtons.get(index).click();
        } catch (StaleElementReferenceException e) {
            // Re-fetch on stale reference — advanced WebDriver technique
            logger.warn("StaleElementReferenceException on approve — re-fetching element");
            List<WebElement> freshApproveButtons = driver.findElements(By.cssSelector("button.btn-success"));
            freshApproveButtons.get(index).click();
        }
        logger.info("Clicked Approve for product[{}]", index);
    }

    /**
     * Rejects the Nth pending product (expects remark to be entered first).
     */
    public void rejectProduct(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(rejectButtons));
        try {
            rejectButtons.get(index).click();
        } catch (StaleElementReferenceException e) {
            logger.warn("StaleElementReferenceException on reject — re-fetching element");
            List<WebElement> freshRejectButtons = driver.findElements(By.cssSelector("button.btn-danger"));
            freshRejectButtons.get(index).click();
        }
        logger.info("Clicked Reject for product[{}]", index);
    }

    public void clickCheckAuthenticity(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(checkAuthenticityButtons));
        checkAuthenticityButtons.get(index).click();
        logger.info("Clicked Check Authenticity for product[{}]", index);
    }

    public void clickViewImage(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(viewImageButtons));
        viewImageButtons.get(index).click();
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isVerifierDashboardDisplayed() {
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                    By.cssSelector("button.btn-success, button.btn-danger")));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public int getPendingProductCount() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(pendingProductCards));
            return pendingProductCards.size();
        } catch (TimeoutException e) {
            return 0;
        }
    }

    public String getToastText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(toastMessage));
            return toastMessage.getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public boolean isApproveButtonEnabled(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(approveButtons));
        return approveButtons.get(index).isEnabled();
    }

    public boolean isRejectButtonEnabled(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(rejectButtons));
        return rejectButtons.get(index).isEnabled();
    }
}

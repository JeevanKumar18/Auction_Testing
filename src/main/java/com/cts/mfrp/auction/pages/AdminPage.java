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
 * Page Object for the Admin Dashboard (http://localhost:4200/admin).
 *
 * Demonstrates:
 *  - Tab navigation
 *  - Complex XPath with multiple conditions
 *  - JavascriptExecutor for visibility checks
 */
public class AdminPage {

    private static final Logger logger = LogManager.getLogger(AdminPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Page elements
    // -----------------------------------------------------------------------

    // Refresh all button
    @FindBy(xpath = "//button[contains(text(),'Refresh All')]")
    private WebElement refreshAllButton;

    // Tab navigation buttons
    @FindBy(css = "button.nav-link[data-tab='overview'], .nav-link")
    private List<WebElement> tabButtons;

    @FindBy(xpath = "//button[contains(@class,'nav-link') and contains(text(),'Overview') or @data-tab='overview']")
    private WebElement overviewTab;

    @FindBy(xpath = "//button[contains(@class,'nav-link') and contains(text(),'Auctions') or @data-tab='auctions']")
    private WebElement auctionsTab;

    @FindBy(xpath = "//button[contains(@class,'nav-link') and contains(text(),'Products') or @data-tab='products']")
    private WebElement productsTab;

    @FindBy(xpath = "//button[contains(@class,'nav-link') and contains(text(),'Verifiers') or @data-tab='verifiers']")
    private WebElement verifiersTab;

    // Auctions table Start / Stop buttons
    @FindBy(xpath = "//table[contains(@class,'admin-table')]//button[contains(@class,'btn-success') and contains(text(),'Start')]")
    private List<WebElement> startAuctionButtons;

    @FindBy(xpath = "//table[contains(@class,'admin-table')]//button[contains(@class,'btn-danger') and contains(text(),'Stop')]")
    private List<WebElement> stopAuctionButtons;

    // Admin table
    @FindBy(css = "table.admin-table")
    private WebElement adminTable;

    // Product search
    @FindBy(css = ".product-search-input")
    private WebElement productSearchInput;

    // Verification filter chips
    @FindBy(css = "button.pf-chip")
    private List<WebElement> productFilterChips;

    // Verifier approve / reject
    @FindBy(xpath = "//div[contains(@class,'verifier-card')]//button[contains(@class,'btn-success')]")
    private List<WebElement> approveVerifierButtons;

    @FindBy(xpath = "//div[contains(@class,'verifier-card')]//button[contains(@class,'btn-danger')]")
    private List<WebElement> rejectVerifierButtons;

    @FindBy(xpath = "//div[contains(@class,'verifier-card')]//textarea")
    private List<WebElement> verifierRemarksInputs;

    // KPI cards on overview
    @FindBy(css = ".kpi-card")
    private List<WebElement> kpiCards;

    // Toast
    @FindBy(xpath = "//div[contains(@class,'toast') or contains(@class,'alert')]")
    private WebElement toastMessage;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public AdminPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Navigation
    // -----------------------------------------------------------------------

    public void navigateToAdminPage() {
        driver.get(AppConstants.ADMIN_URL);
        wait.until(ExpectedConditions.urlContains("/admin"));
        logger.info("Navigated to Admin Dashboard");
    }

    // -----------------------------------------------------------------------
    // Tab actions
    // -----------------------------------------------------------------------

    public void clickAuctionsTab() {
        wait.until(ExpectedConditions.elementToBeClickable(auctionsTab));
        auctionsTab.click();
        logger.info("Clicked Auctions tab");
    }

    public void clickProductsTab() {
        wait.until(ExpectedConditions.elementToBeClickable(productsTab));
        productsTab.click();
        logger.info("Clicked Products tab");
    }

    public void clickVerifiersTab() {
        wait.until(ExpectedConditions.elementToBeClickable(verifiersTab));
        verifiersTab.click();
        logger.info("Clicked Verifiers tab");
    }

    public void clickOverviewTab() {
        wait.until(ExpectedConditions.elementToBeClickable(overviewTab));
        overviewTab.click();
        logger.info("Clicked Overview tab");
    }

    // -----------------------------------------------------------------------
    // Auction management actions
    // -----------------------------------------------------------------------

    public void startAuction(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(startAuctionButtons));
        startAuctionButtons.get(index).click();
        logger.info("Started auction at index: {}", index);
    }

    public void stopAuction(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(stopAuctionButtons));
        stopAuctionButtons.get(index).click();
        logger.info("Stopped auction at index: {}", index);
    }

    // -----------------------------------------------------------------------
    // Product management actions
    // -----------------------------------------------------------------------

    public void searchProduct(String keyword) {
        wait.until(ExpectedConditions.visibilityOf(productSearchInput));
        productSearchInput.clear();
        productSearchInput.sendKeys(keyword);
        logger.info("Searched product: {}", keyword);
    }

    public void clickProductFilterChip(String chipText) {
        wait.until(ExpectedConditions.visibilityOfAllElements(productFilterChips));
        for (WebElement chip : productFilterChips) {
            if (chip.getText().trim().equalsIgnoreCase(chipText)) {
                chip.click();
                logger.info("Clicked filter chip: {}", chipText);
                return;
            }
        }
        logger.warn("Filter chip not found: {}", chipText);
    }

    // -----------------------------------------------------------------------
    // Verifier management
    // -----------------------------------------------------------------------

    public void enterVerifierRemark(int index, String remark) {
        wait.until(ExpectedConditions.visibilityOfAllElements(verifierRemarksInputs));
        verifierRemarksInputs.get(index).clear();
        verifierRemarksInputs.get(index).sendKeys(remark);
    }

    public void approveVerifier(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(approveVerifierButtons));
        approveVerifierButtons.get(index).click();
        logger.info("Approved verifier at index: {}", index);
    }

    public void rejectVerifier(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(rejectVerifierButtons));
        rejectVerifierButtons.get(index).click();
        logger.info("Rejected verifier at index: {}", index);
    }

    public void clickRefreshAll() {
        wait.until(ExpectedConditions.elementToBeClickable(refreshAllButton));
        refreshAllButton.click();
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isAdminPageDisplayed() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".kpi-card, .admin-table, .nav-link")));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isAdminTableDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(adminTable));
            return adminTable.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public int getKpiCardCount() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(kpiCards));
            return kpiCards.size();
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
}

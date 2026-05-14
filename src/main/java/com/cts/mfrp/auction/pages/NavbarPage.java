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

/**
 * Page Object for the Navbar component (shared across all authenticated pages).
 *
 * Demonstrates:
 *  - Partial href CSS selector
 *  - className locator
 *  - tagName-based link locator
 */
public class NavbarPage {

    private static final Logger logger = LogManager.getLogger(NavbarPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Page elements
    // -----------------------------------------------------------------------

    // Brand logo — demonstrates partial href locator
    @FindBy(css = "a.navbar-brand")
    private WebElement brandLogo;

    // Nav links — demonstrated with tagName + text approach via xpath
    @FindBy(xpath = "//a[contains(@href,'/home') or contains(text(),'Home')]")
    private WebElement homeNavLink;

    @FindBy(xpath = "//a[contains(@href,'/wallet') or contains(text(),'Wallet')]")
    private WebElement walletNavLink;

    @FindBy(xpath = "//a[contains(@href,'/admin') or contains(text(),'Admin')]")
    private WebElement adminNavLink;

    @FindBy(xpath = "//a[contains(@href,'/submit-product') or contains(text(),'Sell Item')]")
    private WebElement sellItemNavLink;

    @FindBy(xpath = "//a[contains(@href,'/seller-dashboard') or contains(text(),'Seller')]")
    private WebElement sellerDashboardNavLink;

    @FindBy(xpath = "//a[contains(@href,'/buyer-dashboard') or contains(text(),'Buyer')]")
    private WebElement buyerDashboardNavLink;

    @FindBy(xpath = "//a[contains(@href,'/verifier') or contains(text(),'Verifier')]")
    private WebElement verifierNavLink;

    // Demonstrates className locator for logout
    @FindBy(className = "logout-btn")
    private WebElement logoutButton;

    @FindBy(className = "role-badge")
    private WebElement roleBadge;

    @FindBy(className = "user-chip")
    private WebElement userChip;

    // Search input
    @FindBy(css = ".nav-search-input")
    private WebElement navSearchInput;

    // Navbar toggler for mobile
    @FindBy(css = ".navbar-toggler")
    private WebElement navbarToggler;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public NavbarPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Actions
    // -----------------------------------------------------------------------

    public void clickHome() {
        wait.until(ExpectedConditions.elementToBeClickable(homeNavLink));
        homeNavLink.click();
        logger.info("Clicked Home nav link");
    }

    public void clickWallet() {
        wait.until(ExpectedConditions.elementToBeClickable(walletNavLink));
        walletNavLink.click();
        logger.info("Clicked Wallet nav link");
    }

    public void clickAdmin() {
        wait.until(ExpectedConditions.elementToBeClickable(adminNavLink));
        adminNavLink.click();
        logger.info("Clicked Admin nav link");
    }

    public void clickSellItem() {
        wait.until(ExpectedConditions.elementToBeClickable(sellItemNavLink));
        sellItemNavLink.click();
        logger.info("Clicked Sell Item nav link");
    }

    public void clickSellerDashboard() {
        wait.until(ExpectedConditions.elementToBeClickable(sellerDashboardNavLink));
        sellerDashboardNavLink.click();
    }

    public void clickBuyerDashboard() {
        wait.until(ExpectedConditions.elementToBeClickable(buyerDashboardNavLink));
        buyerDashboardNavLink.click();
    }

    public void clickVerifier() {
        wait.until(ExpectedConditions.elementToBeClickable(verifierNavLink));
        verifierNavLink.click();
    }

    public void clickLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton));
        logoutButton.click();
        logger.info("Clicked Logout");
    }

    public void searchFromNav(String keyword) {
        wait.until(ExpectedConditions.visibilityOf(navSearchInput));
        navSearchInput.clear();
        navSearchInput.sendKeys(keyword);
        navSearchInput.sendKeys(Keys.ENTER);
        logger.info("Nav search: {}", keyword);
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isLoggedIn() {
        try {
            wait.until(ExpectedConditions.visibilityOf(logoutButton));
            return logoutButton.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getRoleBadgeText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(roleBadge));
            return roleBadge.getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public String getUserChipText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(userChip));
            return userChip.getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public boolean isRedirectedToLogin() {
        try {
            return wait.until(ExpectedConditions.urlContains("/login"));
        } catch (TimeoutException e) {
            return false;
        }
    }
}

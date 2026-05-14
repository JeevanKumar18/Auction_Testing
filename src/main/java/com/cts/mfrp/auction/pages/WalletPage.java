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
 * Page Object for the Wallet page (http://localhost:4200/wallet).
 *
 * Demonstrates:
 *  - Form group-scoped locators
 *  - Extracting numeric text with parseDouble
 *  - JS scroll before click
 */
public class WalletPage {

    private static final Logger logger = LogManager.getLogger(WalletPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Page elements
    // -----------------------------------------------------------------------

    // Deposit form
    @FindBy(xpath = "(//input[@formcontrolname='amount'])[1]")
    private WebElement depositAmountInput;

    @FindBy(css = "button.btn-success")
    private WebElement depositButton;

    // Withdraw form
    @FindBy(xpath = "(//input[@formcontrolname='amount'])[2]")
    private WebElement withdrawAmountInput;

    @FindBy(css = "button.btn-danger")
    private WebElement withdrawButton;

    // Balance display
    @FindBy(css = ".wallet-balance-card")
    private WebElement walletBalanceCard;

    @FindBy(css = ".frozen-balance-card")
    private WebElement frozenBalanceCard;

    // Transaction history table
    @FindBy(css = "table.table")
    private WebElement transactionTable;

    // Refresh button
    @FindBy(xpath = "//button[contains(text(),'Refresh')]")
    private WebElement refreshButton;

    // Toast message
    @FindBy(xpath = "//div[contains(@class,'toast') or contains(@class,'alert')]")
    private WebElement toastMessage;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public WalletPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Navigation
    // -----------------------------------------------------------------------

    public void navigateToWalletPage() {
        driver.get(AppConstants.WALLET_URL);
        wait.until(ExpectedConditions.urlContains("/wallet"));
        logger.info("Navigated to Wallet page");
    }

    // -----------------------------------------------------------------------
    // Deposit actions
    // -----------------------------------------------------------------------

    public void enterDepositAmount(String amount) {
        wait.until(ExpectedConditions.visibilityOf(depositAmountInput));
        depositAmountInput.clear();
        depositAmountInput.sendKeys(amount);
        logger.info("Entered deposit amount: {}", amount);
    }

    public void clickDeposit() {
        wait.until(ExpectedConditions.elementToBeClickable(depositButton));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", depositButton);
        depositButton.click();
        logger.info("Clicked Deposit button");
    }

    public void depositAmount(String amount) {
        enterDepositAmount(amount);
        clickDeposit();
    }

    // -----------------------------------------------------------------------
    // Withdraw actions
    // -----------------------------------------------------------------------

    public void enterWithdrawAmount(String amount) {
        wait.until(ExpectedConditions.visibilityOf(withdrawAmountInput));
        withdrawAmountInput.clear();
        withdrawAmountInput.sendKeys(amount);
        logger.info("Entered withdraw amount: {}", amount);
    }

    public void clickWithdraw() {
        wait.until(ExpectedConditions.elementToBeClickable(withdrawButton));
        withdrawButton.click();
        logger.info("Clicked Withdraw button");
    }

    public void withdrawAmount(String amount) {
        enterWithdrawAmount(amount);
        clickWithdraw();
    }

    public void clickRefresh() {
        wait.until(ExpectedConditions.elementToBeClickable(refreshButton));
        refreshButton.click();
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isWalletPageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(walletBalanceCard));
            return walletBalanceCard.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Extracts the numeric wallet balance from the balance card text. */
    public double getWalletBalance() {
        try {
            wait.until(ExpectedConditions.visibilityOf(walletBalanceCard));
            String text = walletBalanceCard.getText()
                    .replaceAll("[^\\d.]", "");
            return Double.parseDouble(text);
        } catch (Exception e) {
            logger.warn("Could not parse wallet balance: {}", e.getMessage());
            return 0.0;
        }
    }

    public double getFrozenBalance() {
        try {
            wait.until(ExpectedConditions.visibilityOf(frozenBalanceCard));
            String text = frozenBalanceCard.getText().replaceAll("[^\\d.]", "");
            return Double.parseDouble(text);
        } catch (Exception e) {
            return 0.0;
        }
    }

    public boolean isTransactionTableDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(transactionTable));
            return transactionTable.isDisplayed();
        } catch (TimeoutException e) {
            return false;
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

    public boolean isDepositButtonEnabled() {
        return depositButton.isEnabled();
    }

    public boolean isWithdrawButtonEnabled() {
        return withdrawButton.isEnabled();
    }
}

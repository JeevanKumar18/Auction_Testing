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
 * Page Object for the Registration page (http://localhost:4200/register).
 *
 * Demonstrates:
 *  - PageFactory with id, css, xpath locators
 *  - Radio button interaction
 *  - Explicit Wait
 */
public class RegisterPage {

    private static final Logger logger = LogManager.getLogger(RegisterPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Page elements
    // -----------------------------------------------------------------------

    @FindBy(id = "name")
    private WebElement nameInput;

    @FindBy(id = "email")
    private WebElement emailInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "phone")
    private WebElement phoneInput;

    // Radio buttons — demonstrates id-based locator
    @FindBy(id = "roleBuyer")
    private WebElement buyerRoleRadio;

    @FindBy(id = "roleSeller")
    private WebElement sellerRoleRadio;

    // Demonstrates css class-based locator
    @FindBy(css = "button.btn-primary")
    private WebElement createAccountButton;

    // Demonstrates linkText locator
    @FindBy(linkText = "Sign in")
    private WebElement signInLink;

    // Field-level validation messages (Angular reactive form error spans)
    @FindBy(xpath = "//input[@id='name']/following-sibling::*[contains(@class,'error') or contains(@class,'invalid')]")
    private WebElement nameError;

    @FindBy(xpath = "//input[@id='email']/following-sibling::*[contains(@class,'error') or contains(@class,'invalid')]")
    private WebElement emailError;

    @FindBy(xpath = "//input[@id='password']/following-sibling::*[contains(@class,'error') or contains(@class,'invalid')]")
    private WebElement passwordError;

    // Toast / alert message
    @FindBy(xpath = "//div[contains(@class,'toast') or contains(@class,'alert')]")
    private WebElement toastMessage;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Actions
    // -----------------------------------------------------------------------

    public void navigateToRegisterPage() {
        driver.get(AppConstants.REGISTER_URL);
        wait.until(ExpectedConditions.visibilityOf(nameInput));
        logger.info("Navigated to register page");
    }

    public void enterName(String name) {
        wait.until(ExpectedConditions.visibilityOf(nameInput));
        nameInput.clear();
        nameInput.sendKeys(name);
    }

    public void enterEmail(String email) {
        emailInput.clear();
        emailInput.sendKeys(email);
    }

    public void enterPassword(String password) {
        passwordInput.clear();
        passwordInput.sendKeys(password);
    }

    public void enterPhone(String phone) {
        phoneInput.clear();
        phoneInput.sendKeys(phone);
    }

    public void selectBuyerRole() {
        if (!buyerRoleRadio.isSelected()) {
            buyerRoleRadio.click();
            logger.info("Selected BUYER role");
        }
    }

    public void selectSellerRole() {
        if (!sellerRoleRadio.isSelected()) {
            sellerRoleRadio.click();
            logger.info("Selected SELLER role");
        }
    }

    public void clickCreateAccount() {
        wait.until(ExpectedConditions.visibilityOf(createAccountButton));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center'});", createAccountButton);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(createAccountButton));
            createAccountButton.click();
        } catch (ElementClickInterceptedException e) {
            logger.warn("Click intercepted on Create Account — falling back to JS click");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", createAccountButton);
        }
        logger.info("Clicked Create Account");
    }

    public void clickSignInLink() {
        wait.until(ExpectedConditions.elementToBeClickable(signInLink));
        signInLink.click();
        logger.info("Clicked Sign In link");
    }

    /** Fills all fields and submits registration. */
    public void registerUser(String name, String email, String password,
                             String phone, String role) {
        enterName(name);
        enterEmail(email);
        enterPassword(password);
        enterPhone(phone);
        if ("SELLER".equalsIgnoreCase(role)) {
            selectSellerRole();
        } else {
            selectBuyerRole();
        }
        clickCreateAccount();
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isRegisterPageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(createAccountButton));
            return createAccountButton.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isNameErrorDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(nameError));
            return nameError.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEmailErrorDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(emailError));
            return emailError.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isPasswordErrorDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(passwordError));
            return passwordError.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getToastMessageText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(toastMessage));
            return toastMessage.getText();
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

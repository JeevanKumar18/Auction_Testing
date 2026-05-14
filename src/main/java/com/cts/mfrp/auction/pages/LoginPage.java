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
 * Page Object for the Login page (http://localhost:4200/login).
 *
 * Demonstrates:
 *  - PageFactory @FindBy with id, cssSelector, xpath, linkText locator strategies
 *  - Explicit Wait (WebDriverWait)
 *  - Multiple window handling for Google / Facebook OAuth popups
 *  - JavascriptExecutor click fallback for intercepted elements
 */
public class LoginPage {

    private static final Logger logger = LogManager.getLogger(LoginPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;
    // Short wait for optional/conditional elements that may not exist in the app
    private final WebDriverWait shortWait;

    // -----------------------------------------------------------------------
    // Page elements
    // -----------------------------------------------------------------------

    @FindBy(id = "email")
    private WebElement emailInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "rememberMe")
    private WebElement rememberMeCheckbox;

    @FindBy(css = ".sign-in-btn")
    private WebElement signInButton;

    @FindBy(css = ".forgot-link")
    private WebElement forgotPasswordLink;

    @FindBy(css = ".register-link")
    private WebElement createAccountLink;

    @FindBy(css = ".input-toggle")
    private WebElement passwordToggleIcon;

    // Error / toast message
    @FindBy(xpath = "//div[contains(@class,'toast') or contains(@class,'alert') or contains(@class,'error-msg') or contains(@class,'invalid-feedback')]")
    private WebElement errorMessage;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public LoginPage(WebDriver driver) {
        this.driver    = driver;
        this.wait      = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Actions
    // -----------------------------------------------------------------------

    public void navigateToLoginPage() {
        driver.get(AppConstants.LOGIN_URL);
        wait.until(ExpectedConditions.visibilityOf(emailInput));
        logger.info("Navigated to login page");
    }

    public void enterEmail(String email) {
        wait.until(ExpectedConditions.visibilityOf(emailInput));
        emailInput.clear();
        emailInput.sendKeys(email);
        logger.info("Entered email: {}", email);
    }

    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOf(passwordInput));
        passwordInput.clear();
        passwordInput.sendKeys(password);
    }

    /**
     * Clicks Sign In with scroll-into-view + JS-executor fallback.
     * Prevents ElementClickInterceptedException caused by Angular overlays / animations.
     */
    public void clickSignIn() {
        wait.until(ExpectedConditions.visibilityOf(signInButton));
        // Scroll the button into the centre of the viewport
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center'});", signInButton);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(signInButton));
            signInButton.click();
        } catch (ElementClickInterceptedException | TimeoutException e) {
            // JS click bypasses overlay / animation intercepts
            logger.warn("Normal click intercepted, falling back to JS click on Sign In");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", signInButton);
        }
        logger.info("Clicked Sign In");
    }

    /** Full login flow. */
    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickSignIn();
    }

    public void checkRememberMe() {
        if (!rememberMeCheckbox.isSelected()) {
            rememberMeCheckbox.click();
        }
    }

    public void uncheckRememberMe() {
        if (rememberMeCheckbox.isSelected()) {
            rememberMeCheckbox.click();
        }
    }

    public void togglePasswordVisibility() {
        wait.until(ExpectedConditions.elementToBeClickable(passwordToggleIcon));
        passwordToggleIcon.click();
    }

    public void clickForgotPassword() {
        wait.until(ExpectedConditions.elementToBeClickable(forgotPasswordLink));
        forgotPasswordLink.click();
    }

    public void clickCreateAccount() {
        wait.until(ExpectedConditions.elementToBeClickable(createAccountLink));
        createAccountLink.click();
    }

    /**
     * Clicks "Back to Home" link. Uses findElements so it doesn't throw if absent.
     * Returns true if the link was found and clicked.
     */
    public boolean clickBackToHome() {
        List<WebElement> links = driver.findElements(
                By.xpath("//a[contains(text(),'Back') and contains(text(),'Home')] | //a[@href='/'] | //a[contains(@class,'back-home')]"));
        if (!links.isEmpty()) {
            links.get(0).click();
            logger.info("Clicked Back to Home");
            return true;
        }
        logger.warn("Back to Home link not found in DOM");
        return false;
    }

    /**
     * Clicks Google login button. Returns true if button exists.
     * Uses findElements to avoid 20-second timeout when button is absent.
     */
    public boolean clickGoogleLogin() {
        List<WebElement> btns = driver.findElements(
                By.xpath("//button[contains(translate(text(),'google','GOOGLE'),'GOOGLE') or contains(@class,'google')]"));
        if (!btns.isEmpty()) {
            btns.get(0).click();
            logger.info("Clicked Google Login");
            return true;
        }
        logger.warn("Google login button not found in DOM");
        return false;
    }

    /**
     * Clicks Facebook login button. Returns true if button exists.
     */
    public boolean clickFacebookLogin() {
        List<WebElement> btns = driver.findElements(
                By.xpath("//button[contains(translate(text(),'facebook','FACEBOOK'),'FACEBOOK') or contains(@class,'facebook')]"));
        if (!btns.isEmpty()) {
            btns.get(0).click();
            logger.info("Clicked Facebook Login");
            return true;
        }
        logger.warn("Facebook login button not found in DOM");
        return false;
    }

    public void closePopupAndReturnToMain(String mainHandle) {
        driver.close();
        driver.switchTo().window(mainHandle);
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isLoginPageDisplayed() {
        try {
            shortWait.until(ExpectedConditions.visibilityOf(emailInput));
            return emailInput.isDisplayed() && signInButton.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isErrorMessageDisplayed() {
        try {
            shortWait.until(ExpectedConditions.visibilityOf(errorMessage));
            return errorMessage.isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }

    public String getErrorMessageText() {
        try {
            shortWait.until(ExpectedConditions.visibilityOf(errorMessage));
            return errorMessage.getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public boolean isPasswordVisible() {
        return "text".equalsIgnoreCase(passwordInput.getAttribute("type"));
    }

    public boolean isRememberMeChecked() {
        return rememberMeCheckbox.isSelected();
    }

    /**
     * Returns true after a successful login — accepts any URL that is NOT the login page.
     * Admin → /admin, Verifier → /verifier, Buyer/Seller → /home all count as success.
     */
    public boolean isLoginSuccessful() {
        try {
            return wait.until(driver ->
                    !driver.getCurrentUrl().contains("/login") &&
                    !driver.getCurrentUrl().equals(AppConstants.LOGIN_URL));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Backward-compat alias for isLoginSuccessful(). */
    public boolean isRedirectedToHome() {
        return isLoginSuccessful();
    }

    public boolean isRedirectedToForgotPassword() {
        try {
            return wait.until(ExpectedConditions.urlContains("forgot-password"));
        } catch (TimeoutException e) {
            return false;
        }
    }
}

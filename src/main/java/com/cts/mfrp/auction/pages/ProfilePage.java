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
 * Page Object for the Profile page.
 *
 * Demonstrates:
 *  - ngModel-bound input selectors (name attribute)
 *  - Modal dialog interaction
 *  - Actions-based double-click to edit
 */
public class ProfilePage {

    private static final Logger logger = LogManager.getLogger(ProfilePage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Page elements — ngModel bound inputs use name attribute
    // -----------------------------------------------------------------------

    @FindBy(css = "input[name='name']")
    private WebElement nameInput;

    @FindBy(css = "input[name='age']")
    private WebElement ageInput;

    @FindBy(css = "input[name='place']")
    private WebElement placeInput;

    @FindBy(css = "textarea[name='about']")
    private WebElement aboutTextarea;

    @FindBy(css = "input[name='phone']")
    private WebElement phoneInput;

    // Demonstrates className locator
    @FindBy(className = "btn-save")
    private WebElement saveButton;

    @FindBy(className = "btn-cancel")
    private WebElement cancelButton;

    @FindBy(className = "close-x")
    private WebElement closeButton;

    // Profile modal overlay
    @FindBy(className = "profile-overlay")
    private WebElement profileOverlay;

    // Profile modal container
    @FindBy(className = "profile-modal")
    private WebElement profileModal;

    // Validation / success messages
    @FindBy(xpath = "//div[contains(@class,'toast') or contains(@class,'alert') or contains(@class,'success')]")
    private WebElement toastMessage;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public ProfilePage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Actions
    // -----------------------------------------------------------------------

    /** Waits for profile modal to be visible. */
    public void waitForProfileModal() {
        wait.until(ExpectedConditions.visibilityOf(profileModal));
        logger.info("Profile modal is visible");
    }

    public void clearAndEnterName(String name) {
        wait.until(ExpectedConditions.visibilityOf(nameInput));
        nameInput.clear();
        nameInput.sendKeys(name);
        logger.info("Entered name: {}", name);
    }

    public void clearAndEnterPhone(String phone) {
        phoneInput.clear();
        phoneInput.sendKeys(phone);
        logger.info("Entered phone: {}", phone);
    }

    public void clearAndEnterPlace(String place) {
        placeInput.clear();
        placeInput.sendKeys(place);
    }

    public void clearAndEnterAbout(String about) {
        aboutTextarea.clear();
        aboutTextarea.sendKeys(about);
    }

    public void clearAndEnterAge(String age) {
        ageInput.clear();
        ageInput.sendKeys(age);
    }

    /** Clears a field using CTRL+A + DELETE — demonstrates keyboard interaction. */
    public void clearFieldWithKeyboard(WebElement field) {
        field.click();
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        field.sendKeys(Keys.DELETE);
    }

    public void clickSave() {
        wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        saveButton.click();
        logger.info("Clicked Update Profile / Save");
    }

    public void clickCancel() {
        wait.until(ExpectedConditions.elementToBeClickable(cancelButton));
        cancelButton.click();
        logger.info("Clicked Cancel");
    }

    public void closeModal() {
        wait.until(ExpectedConditions.elementToBeClickable(closeButton));
        closeButton.click();
        logger.info("Closed profile modal");
    }

    /** Updates name and phone and saves. */
    public void updateProfile(String name, String phone) {
        clearAndEnterName(name);
        clearAndEnterPhone(phone);
        clickSave();
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isProfileModalDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(profileModal));
            return profileModal.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getNameFieldValue() {
        return nameInput.getAttribute("value");
    }

    public String getPhoneFieldValue() {
        return phoneInput.getAttribute("value");
    }

    public String getToastText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(toastMessage));
            return toastMessage.getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public boolean isSaveButtonDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(saveButton));
            return saveButton.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }
}

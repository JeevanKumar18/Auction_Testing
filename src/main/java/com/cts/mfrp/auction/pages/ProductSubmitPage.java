package com.cts.mfrp.auction.pages;

import com.cts.mfrp.auction.constants.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Page Object for the Product Submission form (http://localhost:4200/submit-product).
 *
 * Demonstrates:
 *  - formControlName-based CSS selectors
 *  - Checkbox interaction
 *  - Calendar / date picker using Actions (advanced technique)
 *  - JavascriptExecutor to set date values
 *  - Select for dropdown
 */
public class ProductSubmitPage {

    private static final Logger logger = LogManager.getLogger(ProductSubmitPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Actions actions;

    // -----------------------------------------------------------------------
    // Page elements — formControlName CSS selectors
    // -----------------------------------------------------------------------

    @FindBy(css = "input[formcontrolname='productName']")
    private WebElement productNameInput;

    @FindBy(css = "textarea[formcontrolname='description']")
    private WebElement descriptionInput;

    @FindBy(css = "input[formcontrolname='startingPrice']")
    private WebElement startingPriceInput;

    @FindBy(css = "select[formcontrolname='categoryId']")
    private WebElement categorySelect;

    @FindBy(css = "input[formcontrolname='imageUrl']")
    private WebElement imageUrlInput;

    @FindBy(css = "input[formcontrolname='documentsUrl']")
    private WebElement documentsUrlInput;

    // Date field — demonstrates calendar / Actions interaction
    @FindBy(css = "input[formcontrolname='preferredDate']")
    private WebElement preferredDateInput;

    @FindBy(css = "select[formcontrolname='preferredSlot']")
    private WebElement preferredSlotSelect;

    @FindBy(id = "termsAccepted")
    private WebElement termsCheckbox;

    @FindBy(css = "button.btn-primary")
    private WebElement submitButton;

    // Validation error messages
    @FindBy(xpath = "//input[@formcontrolname='productName']/following-sibling::*[contains(@class,'error') or contains(@class,'invalid-feedback')]")
    private WebElement productNameError;

    @FindBy(xpath = "//input[@formcontrolname='startingPrice']/following-sibling::*[contains(@class,'error') or contains(@class,'invalid-feedback')]")
    private WebElement startingPriceError;

    // Toast / success message
    @FindBy(xpath = "//div[contains(@class,'toast') or contains(@class,'success') or contains(@class,'alert')]")
    private WebElement toastMessage;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public ProductSubmitPage(WebDriver driver) {
        this.driver  = driver;
        this.wait    = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Navigation
    // -----------------------------------------------------------------------

    public void navigateToProductSubmit() {
        driver.get(AppConstants.SUBMIT_PRODUCT_URL);
        wait.until(ExpectedConditions.visibilityOf(productNameInput));
        logger.info("Navigated to product submit page");
    }

    // -----------------------------------------------------------------------
    // Form field actions
    // -----------------------------------------------------------------------

    public void enterProductName(String name) {
        wait.until(ExpectedConditions.visibilityOf(productNameInput));
        productNameInput.clear();
        productNameInput.sendKeys(name);
        logger.info("Entered product name: {}", name);
    }

    public void enterDescription(String description) {
        descriptionInput.clear();
        descriptionInput.sendKeys(description);
    }

    public void enterStartingPrice(String price) {
        startingPriceInput.clear();
        startingPriceInput.sendKeys(price);
        logger.info("Entered starting price: {}", price);
    }

    public void selectCategory(String categoryValue) {
        wait.until(ExpectedConditions.visibilityOf(categorySelect));
        Select select = new Select(categorySelect);
        try {
            select.selectByVisibleText(categoryValue);
        } catch (NoSuchElementException e) {
            select.selectByIndex(1);
        }
        logger.info("Selected category: {}", categoryValue);
    }

    public void enterImageUrl(String url) {
        imageUrlInput.clear();
        imageUrlInput.sendKeys(url);
    }

    public void enterDocumentsUrl(String url) {
        documentsUrlInput.clear();
        documentsUrlInput.sendKeys(url);
    }

    /**
     * Sets the preferred date using JavascriptExecutor to bypass browser date-picker restrictions.
     * Demonstrates: Calendar using Action + JS executor as advanced technique.
     *
     * @param daysFromNow number of days in the future (must be > 0)
     */
    public void selectPreferredDate(int daysFromNow) {
        String dateValue = LocalDate.now()
                .plusDays(daysFromNow)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        // First attempt: click and type with Actions
        try {
            wait.until(ExpectedConditions.elementToBeClickable(preferredDateInput));
            actions.click(preferredDateInput)
                   .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)
                   .sendKeys(dateValue)
                   .sendKeys(Keys.TAB)
                   .perform();
        } catch (Exception e) {
            // Fallback: use JavascriptExecutor to set value directly
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1]; " +
                    "arguments[0].dispatchEvent(new Event('input')); " +
                    "arguments[0].dispatchEvent(new Event('change'));",
                    preferredDateInput, dateValue);
        }
        logger.info("Set preferred date to: {} ({} days from now)", dateValue, daysFromNow);
    }

    /**
     * Sets a past date (invalid) for negative test scenarios.
     */
    public void selectPastDate() {
        String pastDate = LocalDate.now()
                .minusDays(5)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].removeAttribute('min'); " +
                "arguments[0].value = arguments[1]; " +
                "arguments[0].dispatchEvent(new Event('change'));",
                preferredDateInput, pastDate);
        logger.info("Set past date (invalid): {}", pastDate);
    }

    public void selectPreferredSlot(int slotIndex) {
        Select select = new Select(preferredSlotSelect);
        select.selectByIndex(slotIndex);
        logger.info("Selected slot index: {}", slotIndex);
    }

    public void checkTermsAccepted() {
        if (!termsCheckbox.isSelected()) {
            termsCheckbox.click();
            logger.info("Checked Terms & Conditions");
        }
    }

    public void uncheckTermsAccepted() {
        if (termsCheckbox.isSelected()) {
            termsCheckbox.click();
            logger.info("Unchecked Terms & Conditions");
        }
    }

    public void clickSubmitForReview() {
        wait.until(ExpectedConditions.elementToBeClickable(submitButton));
        // Scroll to button first (JS scroll technique)
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", submitButton);
        submitButton.click();
        logger.info("Clicked Submit for Review");
    }

    /** Fills the complete form with valid data and submits. */
    public void submitValidProduct(String name, String description, String price,
                                   String category, String imageUrl) {
        enterProductName(name);
        enterDescription(description);
        enterStartingPrice(price);
        selectCategory(category);
        enterImageUrl(imageUrl);
        selectPreferredDate(3);
        selectPreferredSlot(1);
        checkTermsAccepted();
        clickSubmitForReview();
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isSubmitPageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(productNameInput));
            return productNameInput.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isProductNameErrorDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(productNameError));
            return productNameError.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isStartingPriceErrorDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(startingPriceError));
            return startingPriceError.isDisplayed();
        } catch (Exception e) {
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

    public boolean isTermsChecked() {
        return termsCheckbox.isSelected();
    }

    public boolean isSubmitButtonEnabled() {
        return submitButton.isEnabled();
    }
}

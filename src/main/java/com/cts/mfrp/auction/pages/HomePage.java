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
import java.util.List;

/**
 * Page Object for the Home / Auction Listing page (http://localhost:4200/home).
 *
 * Demonstrates:
 *  - className and css locators
 *  - Select (dropdown) interaction
 *  - Actions for slider interaction
 *  - Stale element re-fetch pattern
 *  - JavascriptExecutor for scrolling
 */
public class HomePage {

    private static final Logger logger = LogManager.getLogger(HomePage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Actions actions;

    // -----------------------------------------------------------------------
    // Page elements
    // -----------------------------------------------------------------------

    // Demonstrates cssSelector locator
    @FindBy(css = ".filter-search-input")
    private WebElement searchInput;

    // Demonstrates cssSelector for select/dropdown
    @FindBy(css = ".filter-select")
    private WebElement categoryDropdown;

    // Demonstrates cssSelector for price slider
    @FindBy(css = ".price-slider")
    private WebElement priceSlider;

    // Demonstrates xpath with text matching
    @FindBy(xpath = "//button[contains(text(),'Reset')]")
    private WebElement resetFiltersButton;

    @FindBy(xpath = "//button[contains(text(),'Refresh')]")
    private WebElement refreshButton;

    // Demonstrates className locator
    @FindBy(className = "auction-card")
    private List<WebElement> auctionCards;

    // Filter chip for LIVE status
    @FindBy(xpath = "//button[contains(@class,'filter-chip') and contains(text(),'LIVE')]")
    private WebElement liveFilterChip;

    @FindBy(xpath = "//button[contains(@class,'filter-chip') and contains(text(),'CREATED')]")
    private WebElement upcomingFilterChip;

    @FindBy(xpath = "//button[contains(@class,'filter-chip') and contains(text(),'ENDED')]")
    private WebElement endedFilterChip;

    // Action buttons on cards
    @FindBy(css = ".action-btn")
    private List<WebElement> auctionActionButtons;

    @FindBy(css = ".watchlist-heart-btn")
    private WebElement watchlistButton;

    // Timer elements inside auction cards
    @FindBy(xpath = "//div[contains(@class,'auction-card')]//span[contains(@class,'timer') or contains(@class,'countdown')]")
    private List<WebElement> auctionTimers;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public HomePage(WebDriver driver) {
        this.driver  = driver;
        this.wait    = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Navigation
    // -----------------------------------------------------------------------

    public void navigateToHomePage() {
        driver.get(AppConstants.HOME_URL);
        wait.until(ExpectedConditions.urlContains("/home"));
        logger.info("Navigated to home page");
    }

    // -----------------------------------------------------------------------
    // Filter actions
    // -----------------------------------------------------------------------

    public void searchAuctions(String keyword) {
        wait.until(ExpectedConditions.visibilityOf(searchInput));
        searchInput.clear();
        searchInput.sendKeys(keyword);
        logger.info("Searched for: {}", keyword);
    }

    /** Selects a category from the dropdown using Select class. */
    public void selectCategory(String categoryName) {
        wait.until(ExpectedConditions.visibilityOf(categoryDropdown));
        Select select = new Select(categoryDropdown);
        select.selectByVisibleText(categoryName);
        logger.info("Selected category: {}", categoryName);
    }

    public void clickLiveFilter() {
        wait.until(ExpectedConditions.elementToBeClickable(liveFilterChip));
        liveFilterChip.click();
        logger.info("Clicked LIVE filter chip");
    }

    public void clickUpcomingFilter() {
        wait.until(ExpectedConditions.elementToBeClickable(upcomingFilterChip));
        upcomingFilterChip.click();
        logger.info("Clicked UPCOMING filter chip");
    }

    public void clickEndedFilter() {
        wait.until(ExpectedConditions.elementToBeClickable(endedFilterChip));
        endedFilterChip.click();
        logger.info("Clicked ENDED filter chip");
    }

    public void clickResetFilters() {
        wait.until(ExpectedConditions.elementToBeClickable(resetFiltersButton));
        resetFiltersButton.click();
        logger.info("Clicked Reset Filters");
    }

    public void clickRefresh() {
        wait.until(ExpectedConditions.elementToBeClickable(refreshButton));
        refreshButton.click();
        logger.info("Clicked Refresh");
    }

    /**
     * Adjusts the price range slider using the Actions class.
     * Demonstrates WebDriver Actions for slider interaction.
     * @param offsetX pixel offset from left edge of slider (negative = left, positive = right)
     */
    public void adjustPriceSlider(int offsetX) {
        wait.until(ExpectedConditions.visibilityOf(priceSlider));
        // Find slider thumb
        WebElement sliderThumb = priceSlider.findElement(
                By.cssSelector("input[type='range'], .slider-thumb, [role='slider']"));
        actions.moveToElement(sliderThumb)
               .clickAndHold()
               .moveByOffset(offsetX, 0)
               .release()
               .perform();
        logger.info("Adjusted price slider by offset: {}px", offsetX);
    }

    // -----------------------------------------------------------------------
    // Auction card interactions
    // -----------------------------------------------------------------------

    public int getAuctionCardCount() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(auctionCards));
            return auctionCards.size();
        } catch (TimeoutException e) {
            return 0;
        }
    }

    /** Clicks the first available "Enter Auction" / action button. */
    public void clickFirstAuctionCard() {
        wait.until(ExpectedConditions.visibilityOfAllElements(auctionActionButtons));
        if (!auctionActionButtons.isEmpty()) {
            // Scroll to element before clicking (demonstrates JS scroll)
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({behavior:'smooth',block:'center'});",
                    auctionActionButtons.get(0));
            auctionActionButtons.get(0).click();
            logger.info("Clicked first auction action button");
        }
    }

    /** Returns text of auction timer for a given card index. */
    public String getAuctionTimerText(int cardIndex) {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(auctionTimers));
            return auctionTimers.get(cardIndex).getText();
        } catch (Exception e) {
            return "";
        }
    }

    /** Hovers over an auction card to reveal watchlist button (Actions hover). */
    public void hoverOverAuctionCard(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(auctionCards));
        if (index < auctionCards.size()) {
            actions.moveToElement(auctionCards.get(index)).perform();
            logger.info("Hovered over auction card index: {}", index);
        }
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isHomePageDisplayed() {
        try {
            return wait.until(ExpectedConditions.urlContains("/home"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean areAuctionCardsVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(auctionCards));
            return !auctionCards.isEmpty();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Re-fetches cards to avoid StaleElementReferenceException after filter changes. */
    public List<WebElement> refreshAndGetAuctionCards() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector(".auction-card")));
        return driver.findElements(By.cssSelector(".auction-card"));
    }

    public String getSelectedCategory() {
        Select select = new Select(categoryDropdown);
        return select.getFirstSelectedOption().getText();
    }
}

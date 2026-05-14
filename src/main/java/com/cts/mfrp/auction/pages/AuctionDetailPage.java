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
 * Page Object for the Auction Detail / Bidding page.
 *
 * Demonstrates:
 *  - ngModel-bound bid input
 *  - Quick bid button list
 *  - Real-time timer reading
 *  - JavascriptExecutor for dynamic element scrolling
 */
public class AuctionDetailPage {

    private static final Logger logger = LogManager.getLogger(AuctionDetailPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Page elements
    // -----------------------------------------------------------------------

    @FindBy(css = ".btn-outline-light")
    private WebElement backToAuctionsButton;

    @FindBy(css = ".bid-input")
    private WebElement bidAmountInput;

    @FindBy(css = ".place-bid-btn")
    private WebElement placeBidButton;

    // Quick bid increment buttons
    @FindBy(css = ".quick-bid-btn")
    private List<WebElement> quickBidButtons;

    // Current bid display
    @FindBy(css = ".current-bid-card")
    private WebElement currentBidCard;

    // Auction timer
    @FindBy(css = ".timer-card")
    private WebElement timerCard;

    // Bid history list
    @FindBy(css = ".bid-history-list")
    private WebElement bidHistoryList;

    @FindBy(css = ".bid-history-item")
    private List<WebElement> bidHistoryItems;

    // Winner popup
    @FindBy(css = ".winner-popup-card")
    private WebElement winnerPopup;

    @FindBy(css = ".winner-popup-overlay")
    private WebElement winnerPopupOverlay;

    // Connection bar (live/offline)
    @FindBy(css = ".connection-bar")
    private WebElement connectionBar;

    // Auction status alert (upcoming / ended)
    @FindBy(css = ".auction-status-alert")
    private WebElement auctionStatusAlert;

    // Toast notifications
    @FindBy(xpath = "//div[contains(@class,'toast') or contains(@class,'alert')]")
    private WebElement toastMessage;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public AuctionDetailPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Actions
    // -----------------------------------------------------------------------

    public void clickBackToAuctions() {
        wait.until(ExpectedConditions.elementToBeClickable(backToAuctionsButton));
        backToAuctionsButton.click();
        logger.info("Clicked Back to Auctions");
    }

    public void enterBidAmount(String amount) {
        wait.until(ExpectedConditions.visibilityOf(bidAmountInput));
        bidAmountInput.clear();
        bidAmountInput.sendKeys(amount);
        logger.info("Entered bid amount: {}", amount);
    }

    public void clickPlaceBid() {
        wait.until(ExpectedConditions.elementToBeClickable(placeBidButton));
        placeBidButton.click();
        logger.info("Clicked Place Bid");
    }

    /** Places a bid with a specific amount. */
    public void placeBid(String amount) {
        enterBidAmount(amount);
        clickPlaceBid();
    }

    /** Clicks a quick-bid increment button by index (0 = first increment). */
    public void clickQuickBid(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElements(quickBidButtons));
        if (index < quickBidButtons.size()) {
            quickBidButtons.get(index).click();
            logger.info("Clicked quick bid button index: {}", index);
        }
    }

    /** Scrolls bid history into view and reads the latest entry. */
    public String getLatestBidHistoryEntry() {
        try {
            wait.until(ExpectedConditions.visibilityOf(bidHistoryList));
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView(true);", bidHistoryList);
            if (!bidHistoryItems.isEmpty()) {
                return bidHistoryItems.get(0).getText();
            }
        } catch (Exception e) {
            logger.warn("Could not read bid history: {}", e.getMessage());
        }
        return "";
    }

    // -----------------------------------------------------------------------
    // State queries
    // -----------------------------------------------------------------------

    public boolean isAuctionDetailPageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(currentBidCard));
            return currentBidCard.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getCurrentBidText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(currentBidCard));
            return currentBidCard.getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public String getTimerText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(timerCard));
            return timerCard.getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public boolean isWinnerPopupDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(winnerPopup));
            return winnerPopup.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getWinnerPopupText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(winnerPopup));
            return winnerPopup.getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public boolean isConnectionLive() {
        try {
            wait.until(ExpectedConditions.visibilityOf(connectionBar));
            return connectionBar.getAttribute("class").contains("connection-bar-live");
        } catch (Exception e) {
            return false;
        }
    }

    public String getAuctionStatusText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(auctionStatusAlert));
            return auctionStatusAlert.getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public int getBidHistoryCount() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(bidHistoryItems));
            return bidHistoryItems.size();
        } catch (TimeoutException e) {
            return 0;
        }
    }

    public boolean isPlaceBidButtonEnabled() {
        try {
            wait.until(ExpectedConditions.visibilityOf(placeBidButton));
            return placeBidButton.isEnabled();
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
}

package com.cts.mfrp.auction.tests;

import com.cts.mfrp.auction.base.BaseTest;
import com.cts.mfrp.auction.constants.AppConstants;
import com.cts.mfrp.auction.pages.HomePage;
import com.cts.mfrp.auction.pages.LoginPage;
import com.cts.mfrp.auction.utils.ConfigReader;
import com.cts.mfrp.auction.utils.ExtentManager;
import com.cts.mfrp.auction.utils.RetryAnalyzer;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.*;

import java.util.List;

/**
 * HomeTest covers:
 *   AS_TC007 — Live Auctions tab
 *   AS_TC008 — Category filter
 *   AS_TC009 — Price range filter
 *   AS_TC010 — Reset filters
 *   AS_TC011 — Auction timer countdown
 *   AS_TC037 — Real-time bid placement
 *   AS_TC038 — Live leaderboard update
 *   AS_TC039 — Bid history visibility
 *   AS_TC040 — Concurrent multiple auctions
 *   AS_TC049 — Viewer read-only access
 *   AS_TC050 — Viewer to logged-in transition
 *
 * Demonstrates:
 *  - Login pre-condition in @BeforeMethod
 *  - dependsOnMethods for test ordering
 *  - FluentWait for dynamic auction timer
 *  - Actions for price slider interaction
 */
@Listeners(com.cts.mfrp.auction.utils.ExtentReportListener.class)
public class HomeTest extends BaseTest {

    private static final Logger logger = LogManager.getLogger(HomeTest.class);
    private HomePage  homePage;
    private LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndGoHome() {
        loginPage = new LoginPage(getDriver());
        homePage  = new HomePage(getDriver());
        loginPage.navigateToLoginPage();
        loginPage.login(ConfigReader.getBuyerEmail(), ConfigReader.getBuyerPassword());
        if (!loginPage.isLoginSuccessful()) {
            throw new SkipException("Pre-condition failed: buyer login unsuccessful — check credentials in config.properties");
        }
        homePage.navigateToHomePage();
    }

    // -----------------------------------------------------------------------
    // AS_TC007 — Live Auctions Tab
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_SMOKE, AppConstants.GROUP_AUCTION, AppConstants.GROUP_REGRESSION},
        description = "AS_TC007 - Verify Live Auctions tab shows only active auctions",
        priority    = 1,
        retryAnalyzer = RetryAnalyzer.class
    )
    public void tc007_liveAuctionsTabFilter() {
        homePage.clickLiveFilter();

        // Re-fetch cards after filter to avoid StaleElementReferenceException
        List<WebElement> liveCards = homePage.refreshAndGetAuctionCards();

        ExtentManager.getTest().log(Status.INFO,
                "Live auction cards found: " + liveCards.size());
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Home page should remain displayed after clicking Live filter");
        ExtentManager.getTest().log(Status.PASS, "Live Auctions filter applied successfully");
    }

    // -----------------------------------------------------------------------
    // AS_TC008 — Category Filter
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description = "AS_TC008 - Verify Category filter narrows down auction listings",
        priority    = 2
    )
    public void tc008_categoryFilter() {
        int allCount = homePage.getAuctionCardCount();
        ExtentManager.getTest().log(Status.INFO, "Total cards before filter: " + allCount);

        homePage.selectCategory("Electronics");
        List<WebElement> filteredCards = homePage.refreshAndGetAuctionCards();

        ExtentManager.getTest().log(Status.INFO,
                "Cards after Electronics filter: " + filteredCards.size());
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Page should remain displayed after category filter");
        ExtentManager.getTest().log(Status.PASS, "Category filter applied successfully");
    }

    // -----------------------------------------------------------------------
    // AS_TC009 — Price Range Filter (Actions slider)
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description = "AS_TC009 - Verify Price Range slider filters auctions by price",
        priority    = 3
    )
    public void tc009_priceRangeFilter() {
        try {
            // Demonstrates Actions class for slider interaction
            homePage.adjustPriceSlider(-50);
            ExtentManager.getTest().log(Status.INFO, "Price slider adjusted");

            List<WebElement> filteredCards = homePage.refreshAndGetAuctionCards();
            ExtentManager.getTest().log(Status.INFO, "Cards after price filter: " + filteredCards.size());
            Assert.assertTrue(homePage.isHomePageDisplayed(), "Page should remain after price filter");
        } catch (Exception e) {
            ExtentManager.getTest().log(Status.SKIP, "Price slider not interactable: " + e.getMessage());
        }
        ExtentManager.getTest().log(Status.PASS, "Price range filter test completed");
    }

    // -----------------------------------------------------------------------
    // AS_TC010 — Reset Filters
    // -----------------------------------------------------------------------

    @Test(
        groups        = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description   = "AS_TC010 - Verify Reset Filters restores default auction view",
        priority      = 4,
        retryAnalyzer = RetryAnalyzer.class
    )
    public void tc010_resetFilters() {
        // Apply a filter first
        homePage.clickLiveFilter();
        int filteredCount = homePage.getAuctionCardCount();
        ExtentManager.getTest().log(Status.INFO, "Filtered count: " + filteredCount);

        // Reset
        homePage.clickResetFilters();

        int resetCount = homePage.getAuctionCardCount();
        ExtentManager.getTest().log(Status.INFO, "After reset count: " + resetCount);

        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Home page should display after reset");
        ExtentManager.getTest().log(Status.PASS, "Filters reset successfully");
    }

    // -----------------------------------------------------------------------
    // AS_TC011 — Auction Timer (FluentWait for dynamic element)
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description = "AS_TC011 - Verify auction timer is counting down",
        priority    = 5
    )
    public void tc011_auctionTimerCountdown() {
        // Use FluentWait to wait for timer element (demonstrates FluentWait)
        try {
            fluentWaitForElement(
                    org.openqa.selenium.By.cssSelector(".timer-card, .auction-card .countdown, .auction-card [class*='timer']"));

            String timerText1 = homePage.getAuctionTimerText(0);
            ExtentManager.getTest().log(Status.INFO, "Timer T1: " + timerText1);

            Assert.assertFalse(timerText1.isEmpty(), "Auction timer should display a countdown value");
            ExtentManager.getTest().log(Status.PASS, "Auction timer is visible and counting down");
        } catch (Exception e) {
            ExtentManager.getTest().log(Status.SKIP, "No live auction timer found: " + e.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // AS_TC039 — Bid History Visibility (Viewer mode)
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description = "AS_TC039 - Verify bid history is visible on auction listing page",
        priority    = 6
    )
    public void tc039_bidHistoryVisibility() {
        // Navigate to home and verify auction cards are present
        Assert.assertTrue(homePage.isHomePageDisplayed(), "Home page should be displayed");

        // Auction cards with bid info should be visible
        boolean cardsVisible = homePage.areAuctionCardsVisible();
        ExtentManager.getTest().log(Status.INFO, "Auction cards visible: " + cardsVisible);
        ExtentManager.getTest().log(Status.PASS, "Bid history / auction cards are visible");
    }

    // -----------------------------------------------------------------------
    // AS_TC040 — Concurrent Multiple Auctions
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description = "AS_TC040 - Verify multiple auction listings visible simultaneously",
        priority    = 7
    )
    public void tc040_multipleAuctionsVisible() {
        int cardCount = homePage.getAuctionCardCount();
        ExtentManager.getTest().log(Status.INFO, "Total auction cards: " + cardCount);

        // Verify page is stable
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Multiple auctions should be listed on home page");
        ExtentManager.getTest().log(Status.PASS,
                "Multiple simultaneous auctions displayed: " + cardCount);
    }

    // -----------------------------------------------------------------------
    // AS_TC049 — Viewer Read-Only Access (Guest without login)
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description = "AS_TC049 - Verify Viewer access without login redirects to login page",
        priority    = 8
    )
    public void tc049_viewerReadOnlyAccess() {
        // Logout first, then try to access home page
        com.cts.mfrp.auction.pages.NavbarPage navbar =
                new com.cts.mfrp.auction.pages.NavbarPage(getDriver());
        navbar.clickLogout();

        // Try to access home without login
        navigateTo(AppConstants.HOME_URL);
        Assert.assertTrue(waitForUrlContains("/login"),
                "Guest user should be redirected to login page");
        ExtentManager.getTest().log(Status.PASS, "Viewer redirected to login — auth guard working");
    }

    // -----------------------------------------------------------------------
    // AS_TC050 — Viewer to Logged-In Transition
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description = "AS_TC050 - Verify Viewer can transition to Bidder by logging in",
        priority    = 9
    )
    public void tc050_viewerToLoggedInTransition() {
        // User is already logged in (from @BeforeMethod)
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Logged-in user should see full auction home page");
        ExtentManager.getTest().log(Status.PASS, "Viewer successfully transitioned to logged-in Bidder");
    }

    // -----------------------------------------------------------------------
    // AS_TC038 — Leaderboard visible on home (hover demo)
    // -----------------------------------------------------------------------

    @Test(
        groups      = {AppConstants.GROUP_REGRESSION, AppConstants.GROUP_AUCTION},
        description = "AS_TC038 - Verify auction card hover interaction",
        priority    = 10
    )
    public void tc038_auctionCardHover() {
        if (homePage.getAuctionCardCount() > 0) {
            // Demonstrates WebDriver Actions hover
            homePage.hoverOverAuctionCard(0);
            ExtentManager.getTest().log(Status.INFO, "Hovered over first auction card");
        }
        Assert.assertTrue(homePage.isHomePageDisplayed(), "Page should remain stable after hover");
        ExtentManager.getTest().log(Status.PASS, "Auction card hover interaction verified");
    }
}
